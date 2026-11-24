package com.nesyou.popli.data.user

import androidx.datastore.core.DataStore
import com.nesyou.popli.data.core.AppDispatchers
import com.nesyou.popli.data.user.local.models.UserSession
import com.nesyou.popli.data.user.repositories.impl.ProfileRepositoryImpl
import com.nesyou.popli.domain.user.models.MyReviewsFilter
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.content.TextContent
import io.ktor.http.contentType
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ProfileMyReviewsRepositoryTest {
    @Test
    fun listsWrittenReviewsWithDefaultsAndMapsNestedDetails() = runBlocking {
        withRepository({ request ->
            assertEquals("/api/v1/reviews/mine", request.url.encodedPath)
            assertEquals(HttpMethod.Get, request.method)
            assertEquals("1", request.url.parameters["page"])
            assertEquals("20", request.url.parameters["perPage"])
            assertEquals("all", request.url.parameters["filter"])
            pageJson
        }) { repository ->
            val page = repository.getMyReviews()
            val review = page.data.single()
            assertEquals("01ARZ3NDEKTSV4RRFFQ69G5FAV", review.id)
            assertEquals(5, review.rating)
            assertNull(review.comment)
            assertEquals("2026-11-24T10:00:00Z", review.createdAt)
            assertEquals("01ARZ3NDEKTSV4RRFFQ69G5FAW", review.orderId)
            assertEquals("buyer-id", review.reviewer.id)
            assertEquals("Buyer", review.reviewer.name)
            assertNull(review.reviewer.username)
            assertNull(review.reviewer.avatarUrl)
            assertEquals("seller-id", review.seller.id)
            assertEquals("Seller", review.seller.name)
            assertEquals("seller", review.seller.username)
            assertEquals("https://example.test/avatar.jpg", review.seller.avatarUrl)
            assertEquals("product-id", review.product.id)
            assertEquals("Air Jordan 4", review.product.title)
            assertNull(review.product.imageUrl)
            assertEquals(1, page.currentPage)
            assertEquals(2, page.lastPage)
            assertEquals(20, page.perPage)
            assertEquals(21L, page.total)
            assertTrue(page.hasNextPage)
        }
    }

    @Test
    fun sendsEveryFilterAndCustomPagination() = runBlocking {
        for ((filter, value) in listOf(
            MyReviewsFilter.All to "all", MyReviewsFilter.Positive to "positive",
            MyReviewsFilter.Neutral to "neutral", MyReviewsFilter.Negative to "negative",
        )) {
            withRepository({ request ->
                assertEquals(value, request.url.parameters["filter"])
                assertEquals("2", request.url.parameters["page"])
                assertEquals("50", request.url.parameters["perPage"])
                emptyPageJson
            }) { repository ->
                assertTrue(repository.getMyReviews(page = 2, perPage = 50, filter = filter).data.isEmpty())
            }
        }
    }

    @Test
    fun mapsEmptyPageAndSummaryWithoutInventingAnAverage() = runBlocking {
        withRepository({ request ->
            if (request.url.encodedPath.endsWith("/summary")) emptySummaryJson else emptyPageJson
        }) { repository ->
            val page = repository.getMyReviews()
            assertTrue(page.data.isEmpty())
            assertEquals(0L, page.total)
            assertFalse(page.hasNextPage)
            val summary = repository.getMyReviewsSummary()
            assertEquals(0L, summary.total)
            assertNull(summary.averageRating)
            assertEquals(0.0, summary.positivePercentage)
            assertEquals(0L, summary.counts.all)
            assertEquals(0L, summary.counts.positive)
            assertEquals(0L, summary.counts.neutral)
            assertEquals(0L, summary.counts.negative)
        }
    }

    @Test
    fun fetchesSummaryIndependentOfListFilter() = runBlocking {
        withRepository({ request ->
            assertEquals("/api/v1/reviews/mine/summary", request.url.encodedPath)
            assertEquals(HttpMethod.Get, request.method)
            assertTrue(request.url.parameters.isEmpty())
            """{"total":3,"averageRating":3.7,"positivePercentage":66.7,"counts":{"positive":2,"neutral":0,"negative":1}}"""
        }) { repository ->
            val summary = repository.getMyReviewsSummary()
            assertEquals(3L, summary.total)
            assertEquals(3.7, summary.averageRating)
            assertEquals(66.7, summary.positivePercentage)
            assertEquals(3L, summary.counts.all)
            assertEquals(2L, summary.counts.positive)
            assertEquals(0L, summary.counts.neutral)
            assertEquals(1L, summary.counts.negative)
        }
    }

    @Test
    fun updatesReviewAndExplicitlySendsNullToClearComment() = runBlocking {
        for (comment in listOf(null, "Excellent", "", "😀".repeat(2000))) {
            withRepository({ request ->
                assertEquals("/api/v1/reviews/01ARZ3NDEKTSV4RRFFQ69G5FAV", request.url.encodedPath)
                assertEquals(HttpMethod.Put, request.method)
                val body = Json.parseToJsonElement((request.body as TextContent).text).jsonObject
                assertEquals(5, body.getValue("rating").jsonPrimitive.int)
                assertTrue("comment" in body)
                assertEquals(comment, body.getValue("comment").jsonPrimitive.contentOrNull)
                reviewJson
            }) { repository ->
                assertEquals("01ARZ3NDEKTSV4RRFFQ69G5FAV", repository.updateMyReview(reviewId = "01ARZ3NDEKTSV4RRFFQ69G5FAV", rating = 5, comment = comment).id)
            }
        }
    }

    @Test
    fun deletesReviewWithEmptyNoContentResponse() = runBlocking {
        withRepository({ request ->
            assertEquals("/api/v1/reviews/01ARZ3NDEKTSV4RRFFQ69G5FAV", request.url.encodedPath)
            assertEquals(HttpMethod.Delete, request.method)
            "null"
        }, HttpStatusCode.NoContent) { repository -> repository.deleteMyReview(reviewId = "01ARZ3NDEKTSV4RRFFQ69G5FAV") }
    }

    @Test
    fun rejectsInvalidInputsBeforeNetworkAccess() = runBlocking {
        withRepository({ error("Invalid arguments must not reach the server") }) { repository ->
            for ((page, perPage) in listOf(0 to 20, -1 to 20, 1 to 0, 1 to 101)) {
                assertFailsWith<IllegalArgumentException> { repository.getMyReviews(page = page, perPage = perPage) }
            }
            for (rating in listOf(0, 6)) {
                assertFailsWith<IllegalArgumentException> { repository.updateMyReview(reviewId = "01ARZ3NDEKTSV4RRFFQ69G5FAV", rating = rating, comment = null) }
            }
            for (comment in listOf("x".repeat(2001), "😀".repeat(2001))) {
                assertFailsWith<IllegalArgumentException> {
                    repository.updateMyReview(reviewId = "01ARZ3NDEKTSV4RRFFQ69G5FAV", rating = 5, comment = comment)
                }
            }
        }
    }

    @Test
    fun createsReviewForCompletedOrder() = runBlocking {
        withRepository({ request ->
            assertEquals("/api/v1/orders/order-id/review", request.url.encodedPath)
            assertEquals(HttpMethod.Post, request.method)
            val body = Json.parseToJsonElement((request.body as TextContent).text).jsonObject
            assertEquals(5, body.getValue("rating").jsonPrimitive.int)
            assertEquals("Excellent", body.getValue("comment").jsonPrimitive.contentOrNull)
            reviewJson
        }, HttpStatusCode.Created) { repository ->
            val review = repository.createReview(orderId = "order-id", rating = 5, comment = "Excellent")
            assertEquals("01ARZ3NDEKTSV4RRFFQ69G5FAV", review.id)
            assertEquals("2026-11-24T10:00:00Z", review.updatedAt)
        }
    }

    @Test
    fun listsSellerReviewsAndPreservesNullableReviewerDetails() = runBlocking {
        withRepository({ request ->
            assertEquals("/api/v1/users/seller-id/reviews", request.url.encodedPath)
            assertEquals("100", request.url.parameters["perPage"])
            """[${reviewJson.replace("\"Buyer\"", "null")} ]"""
        }) { repository ->
            val page = repository.getReviews(sellerId = "seller-id", page = 2, perPage = 100)
            assertEquals(2, page.currentPage)
            assertEquals(100, page.perPage)
            assertNull(page.data.single().reviewer.name)
        }
    }

    @Test
    fun fetchesSellerSummary() = runBlocking {
        withRepository({ request ->
            assertEquals("/api/v1/users/seller-id/reviews/summary", request.url.encodedPath)
            emptySummaryJson
        }) { repository ->
            assertNull(repository.getReviewsSummary(sellerId = "seller-id").averageRating)
        }
    }

    @Test
    fun listsAndDeletesReviewsForModeration() = runBlocking {
        withRepository({ request ->
            assertEquals("/api/v1/admin/reviews", request.url.encodedPath)
            assertEquals("negative", request.url.parameters["filter"])
            pageJson
        }) { repository ->
            assertEquals(1, repository.getReviewsForModeration(filter = MyReviewsFilter.Negative).data.size)
        }
        withRepository({ request ->
            assertEquals(HttpMethod.Delete, request.method)
            assertEquals("/api/v1/admin/reviews/review-id", request.url.encodedPath)
            ""
        }, HttpStatusCode.NoContent) { repository ->
            repository.deleteReviewForModeration(reviewId = "review-id")
        }
    }

    @Test
    fun propagatesServerFailuresForEveryOperation() = runBlocking {
        for (status in listOf(HttpStatusCode.Unauthorized, HttpStatusCode.Forbidden, HttpStatusCode.NotFound, HttpStatusCode.UnprocessableEntity)) {
            withRepository({ "null" }, status) { repository ->
                val operations: List<suspend () -> Unit> = listOf(
                    { repository.getMyReviews() }, { repository.getMyReviewsSummary() },
                    { repository.updateMyReview(reviewId = "01ARZ3NDEKTSV4RRFFQ69G5FAV", rating = 5, comment = null) },
                    { repository.deleteMyReview(reviewId = "01ARZ3NDEKTSV4RRFFQ69G5FAV") },
                    { repository.createReview(orderId = "order-id", rating = 5, comment = null) },
                    { repository.getReviews(sellerId = "seller-id") },
                    { repository.getReviewsSummary(sellerId = "seller-id") },
                    { repository.getReviewsForModeration() },
                    { repository.deleteReviewForModeration(reviewId = "review-id") },
                )
                for (operation in operations) {
                    val failure = assertFailsWith<ClientRequestException> { operation() }
                    assertEquals(status, failure.response.status)
                }
            }
        }
    }
}

private suspend fun withRepository(
    response: (io.ktor.client.request.HttpRequestData) -> String,
    status: HttpStatusCode = HttpStatusCode.OK,
    block: suspend (ProfileRepositoryImpl) -> Unit,
) {
    val client = HttpClient(MockEngine { request ->
        val data = response(request)
        respond(
            content = if (status == HttpStatusCode.NoContent) "" else """{"success":${status.value in 200..299},"data":$data,"meta":{"page":${request.url.parameters["page"] ?: 1},"perPage":${request.url.parameters["perPage"] ?: 20},"total":${if (data == pageJson) 21 else 0}}}""",
            status = status,
            headers = headersOf(HttpHeaders.ContentType, "application/json"),
        )
    }) {
        expectSuccess = true
        defaultRequest { url("https://example.test/api/v1/"); contentType(ContentType.Application.Json) }
        install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
    }
    try {
        block(ProfileRepositoryImpl(
            httpClient = client,
            appDispatchers = AppDispatchers(),
            userSessionDataSource = reviewStore,
            authSessionManager = com.nesyou.popli.data.user.session.AuthSessionManager(reviewStore),
        ))
    } finally { client.close() }
}

private val reviewStore = object : DataStore<UserSession> {
    override val data = flowOf(UserSession())
    override suspend fun updateData(transform: suspend (UserSession) -> UserSession): UserSession =
        error("Reviews must not update the user session")
}

private val reviewJson = """{
    "id":"01ARZ3NDEKTSV4RRFFQ69G5FAV","rating":5,"comment":null,"createdAt":"2026-11-24T10:00:00Z","updatedAt":"2026-11-24T10:00:00Z","orderId":"01ARZ3NDEKTSV4RRFFQ69G5FAW",
    "reviewer":{"id":"buyer-id","name":"Buyer","username":null,"avatarUrl":null},
    "seller":{"id":"seller-id","name":"Seller","username":"seller","avatarUrl":"https://example.test/avatar.jpg"},
    "product":{"id":"product-id","title":"Air Jordan 4","imageUrl":null}
}"""
private val pageJson = """[$reviewJson]"""
private val emptyPageJson = """[]"""
private val emptySummaryJson = """{"total":0,"averageRating":null,"positivePercentage":0,"counts":{"positive":0,"neutral":0,"negative":0}}"""
