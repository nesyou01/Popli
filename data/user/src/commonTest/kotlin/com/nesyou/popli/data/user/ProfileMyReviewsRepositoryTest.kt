package com.nesyou.popli.data.user

import androidx.datastore.core.DataStore
import com.nesyou.popli.data.core.AppDispatchers
import com.nesyou.popli.data.user.local.models.UserSession
import com.nesyou.popli.data.user.repositories.impl.EditProfileRepositoryImpl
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
            assertEquals("/api/v1/profile/my-reviews", request.url.encodedPath)
            assertEquals(HttpMethod.Get, request.method)
            assertEquals("1", request.url.parameters["page"])
            assertEquals("20", request.url.parameters["per_page"])
            assertEquals("all", request.url.parameters["filter"])
            pageJson
        }) { repository ->
            val page = repository.getMyReviews()
            val review = page.data.single()
            assertEquals(71L, review.id)
            assertEquals(5, review.rating)
            assertNull(review.comment)
            assertNull(review.createdAt)
            assertEquals(81L, review.orderId)
            assertEquals(9L, review.reviewer.id)
            assertEquals("Buyer", review.reviewer.name)
            assertNull(review.reviewer.username)
            assertNull(review.reviewer.avatarUrl)
            assertEquals(10L, review.seller.id)
            assertEquals("Seller", review.seller.name)
            assertEquals("seller", review.seller.username)
            assertEquals("https://example.test/avatar.jpg", review.seller.avatarUrl)
            assertEquals(21L, review.product.id)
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
                assertEquals("50", request.url.parameters["per_page"])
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
            assertEquals("/api/v1/profile/my-reviews/summary", request.url.encodedPath)
            assertEquals(HttpMethod.Get, request.method)
            assertTrue(request.url.parameters.isEmpty())
            """{"total":3,"average_rating":3.7,"positive_percentage":66.7,"counts":{"all":3,"positive":2,"neutral":0,"negative":1}}"""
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
                assertEquals("/api/v1/profile/my-reviews/71", request.url.encodedPath)
                assertEquals(HttpMethod.Put, request.method)
                val body = Json.parseToJsonElement((request.body as TextContent).text).jsonObject
                assertEquals(5, body.getValue("rating").jsonPrimitive.int)
                assertTrue("comment" in body)
                assertEquals(comment, body.getValue("comment").jsonPrimitive.contentOrNull)
                """{"review":$reviewJson}"""
            }) { repository ->
                assertEquals(71L, repository.updateMyReview(reviewId = 71, rating = 5, comment = comment).id)
            }
        }
    }

    @Test
    fun deletesReviewWithNullResponseData() = runBlocking {
        withRepository({ request ->
            assertEquals("/api/v1/profile/my-reviews/71", request.url.encodedPath)
            assertEquals(HttpMethod.Delete, request.method)
            "null"
        }) { repository -> repository.deleteMyReview(reviewId = 71) }
    }

    @Test
    fun rejectsInvalidInputsBeforeNetworkAccess() = runBlocking {
        withRepository({ error("Invalid arguments must not reach the server") }) { repository ->
            for ((page, perPage) in listOf(0 to 20, -1 to 20, 1 to 0, 1 to 51)) {
                assertFailsWith<IllegalArgumentException> { repository.getMyReviews(page = page, perPage = perPage) }
            }
            for (rating in listOf(0, 6)) {
                assertFailsWith<IllegalArgumentException> { repository.updateMyReview(reviewId = 71, rating = rating, comment = null) }
            }
            for (comment in listOf("x".repeat(2001), "😀".repeat(2001))) {
                assertFailsWith<IllegalArgumentException> {
                    repository.updateMyReview(reviewId = 71, rating = 5, comment = comment)
                }
            }
        }
    }

    @Test
    fun propagatesServerFailuresForEveryOperation() = runBlocking {
        for (status in listOf(HttpStatusCode.Unauthorized, HttpStatusCode.Forbidden, HttpStatusCode.NotFound, HttpStatusCode.UnprocessableEntity)) {
            withRepository({ "null" }, status) { repository ->
                val operations: List<suspend () -> Unit> = listOf(
                    { repository.getMyReviews() }, { repository.getMyReviewsSummary() },
                    { repository.updateMyReview(reviewId = 71, rating = 5, comment = null) },
                    { repository.deleteMyReview(reviewId = 71) },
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
        respond(
            content = """{"success":${status == HttpStatusCode.OK},"message":"Reviews","data":${response(request)}}""",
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
            editProfileRepository = EditProfileRepositoryImpl(
                httpClient = client,
                appDispatchers = AppDispatchers(),
                userSessionDataSource = object : DataStore<UserSession> {
                    override val data = flowOf(UserSession())
                    override suspend fun updateData(transform: suspend (UserSession) -> UserSession): UserSession =
                        error("Reviews must not update the user session")
                },
            ),
        ))
    } finally { client.close() }
}

private val reviewJson = """{
    "id":71,"rating":5,"comment":null,"created_at":null,"order_id":81,
    "reviewer":{"id":9,"name":"Buyer","username":null,"avatar_url":null},
    "seller":{"id":10,"name":"Seller","username":"seller","avatar_url":"https://example.test/avatar.jpg"},
    "product":{"id":21,"title":"Air Jordan 4","image_url":null}
}"""
private val pageJson = """{"data":[$reviewJson],"links":{},"meta":{"current_page":1,"last_page":2,"per_page":20,"total":21}}"""
private val emptyPageJson = """{"data":[],"links":{},"meta":{"current_page":1,"last_page":1,"per_page":20,"total":0}}"""
private val emptySummaryJson = """{"total":0,"average_rating":null,"positive_percentage":0,"counts":{"all":0,"positive":0,"neutral":0,"negative":0}}"""
