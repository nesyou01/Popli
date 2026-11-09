package com.nesyou.popli.data.support

import com.nesyou.popli.data.core.AppDispatchers
import com.nesyou.popli.data.support.repositories.SupportRepositoryImpl
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.ServerResponseException
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.JsonConvertException
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SupportRepositoryTest {
    @Test
    fun loadsPublicSupportHomeWithNullableEmailAndTopicMetadata() = runBlocking {
        withRepository({ request ->
            assertEquals(HttpMethod.Get, request.method)
            assertEquals("/api/v1/support", request.url.encodedPath)
            assertTrue(request.url.parameters.isEmpty())
            assertNull(request.headers[HttpHeaders.Authorization])
            """{"email":null,"topics":[$topicJson]}"""
        }) { repository ->
            val home = repository.getSupport()
            assertNull(home.email)
            val topic = home.topics.single()
            assertEquals(1L, topic.id)
            assertEquals("Orders & Delivery", topic.title)
            assertEquals("orders-delivery", topic.slug)
            assertEquals("Track your orders", topic.description)
            assertEquals("package", topic.icon)
            assertEquals("https://example.test/icons/package.svg", topic.iconUrl)
        }
    }

    @Test
    fun preservesConfiguredEmailAndEmptyHomeTopics() = runBlocking {
        withRepository({ """{"email":"support@example.test","topics":[]}""" }) { repository ->
            val home = repository.getSupport()
            assertEquals("support@example.test", home.email)
            assertTrue(home.topics.isEmpty())
        }
    }

    @Test
    fun loadsTopicBySlugWithOrderedArticleSummariesWithoutBodies() = runBlocking {
        withRepository({ request ->
            assertEquals(HttpMethod.Get, request.method)
            assertEquals("/api/v1/support/topics/orders-delivery", request.url.encodedPath)
            topicJson.dropLast(1) + ""","articles":[$summaryJson,{"id":2,"title":"Confirm receipt","slug":"confirm-order-received","summary":"Confirm delivery"}]}"""
        }) { repository ->
            val details = repository.getTopic(slug = "orders-delivery")
            assertEquals(1L, details.topic.id)
            assertEquals("orders-delivery", details.topic.slug)
            assertEquals("https://example.test/icons/package.svg", details.topic.iconUrl)
            assertEquals(listOf(1L, 2L), details.articles.map { it.id })
            val article = details.articles.first()
            assertEquals("Order status", article.title)
            assertEquals("understand-order-status", article.slug)
            assertEquals("Understand your purchase", article.summary)
        }
    }

    @Test
    fun mapsEmptyTopicWithoutInventingArticles() = runBlocking {
        withRepository({ topicJson.dropLast(1) + ""","articles":[]}""" }) { repository ->
            assertTrue(repository.getTopic(slug = "orders-delivery").articles.isEmpty())
        }
    }

    @Test
    fun loadsCompleteArticleWithPlainTextBodyAndParentTopic() = runBlocking {
        withRepository({ request ->
            assertEquals(HttpMethod.Get, request.method)
            assertEquals("/api/v1/support/articles/understand-order-status", request.url.encodedPath)
            summaryJson.dropLast(1) + ""","body":"First paragraph.\n\nSecond paragraph.","body_format":"plain_text","topic":$topicJson}"""
        }) { repository ->
            val article = repository.getArticle(slug = "understand-order-status")
            assertEquals(1L, article.id)
            assertEquals("Order status", article.title)
            assertEquals("understand-order-status", article.slug)
            assertEquals("Understand your purchase", article.summary)
            assertEquals("First paragraph.\n\nSecond paragraph.", article.body)
            assertEquals("plain_text", article.bodyFormat)
            assertEquals("orders-delivery", article.topic.slug)
            assertEquals("package", article.topic.icon)
            assertEquals("https://example.test/icons/package.svg", article.topic.iconUrl)
        }
    }

    @Test
    fun encodesSlugsAsSinglePathSegmentsWithoutCreatingQueries() = runBlocking {
        val slug = "payments/refunds?from=app#help"
        withRepository({ request ->
            assertEquals(slug, request.url.segments.last())
            assertTrue(request.url.encodedPath.contains("%2F"))
            assertTrue(request.url.parameters.isEmpty())
            assertEquals("", request.url.fragment)
            if (request.url.encodedPath.contains("/topics/")) topicJson.dropLast(1) + ""","articles":[]}"""
            else summaryJson.dropLast(1) + ""","body":"Help","body_format":"plain_text","topic":$topicJson}"""
        }) { repository ->
            repository.getTopic(slug = slug)
            repository.getArticle(slug = slug)
        }
    }

    @Test
    fun rejectsBlankSlugsBeforeNetworkAccess() = runBlocking {
        withRepository({ error("Blank slugs must not reach the server") }) { repository ->
            for (slug in listOf("", " ", "\n")) {
                assertFailsWith<IllegalArgumentException> { repository.getTopic(slug = slug) }
                assertFailsWith<IllegalArgumentException> { repository.getArticle(slug = slug) }
            }
        }
    }

    @Test
    fun propagatesNotFoundAndServerErrors() = runBlocking {
        for (status in listOf(HttpStatusCode.NotFound, HttpStatusCode.ServiceUnavailable)) {
            withRepository({ "null" }, status) { repository ->
                val operations: List<suspend () -> Unit> = listOf(
                    { repository.getSupport() },
                    { repository.getTopic(slug = "missing") },
                    { repository.getArticle(slug = "missing") },
                )
                for (operation in operations) {
                    if (status == HttpStatusCode.NotFound) {
                        assertEquals(status, assertFailsWith<ClientRequestException> { operation() }.response.status)
                    } else {
                        assertEquals(status, assertFailsWith<ServerResponseException> { operation() }.response.status)
                    }
                }
            }
        }
    }

    @Test
    fun rejectsMissingEnvelopeDataAndIncompleteArticleDetails() = runBlocking {
        withRepository({ "null" }) { repository ->
            assertFailsWith<IllegalArgumentException> { repository.getSupport() }
            assertFailsWith<IllegalArgumentException> { repository.getTopic(slug = "orders-delivery") }
            assertFailsWith<IllegalArgumentException> { repository.getArticle(slug = "understand-order-status") }
        }
        withRepository({ topicJson }) { repository ->
            assertFailsWith<IllegalArgumentException> { repository.getTopic(slug = "orders-delivery") }
        }
        withRepository({ summaryJson }) { repository ->
            assertFailsWith<JsonConvertException> { repository.getArticle(slug = "understand-order-status") }
        }
    }

    @Test
    fun propagatesCancellation() = runBlocking {
        withRepository({ throw CancellationException("Screen left") }) { repository ->
            assertFailsWith<CancellationException> { repository.getSupport() }
        }
    }
}

private suspend fun withRepository(
    response: (io.ktor.client.request.HttpRequestData) -> String,
    status: HttpStatusCode = HttpStatusCode.OK,
    block: suspend (SupportRepositoryImpl) -> Unit,
) {
    val client = HttpClient(MockEngine { request ->
        respond(
            content = """{"success":${status == HttpStatusCode.OK},"message":"Support","data":${response(request)}}""",
            status = status,
            headers = headersOf(HttpHeaders.ContentType, "application/json"),
        )
    }) {
        expectSuccess = true
        defaultRequest { url("https://example.test/api/v1/") }
        install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
    }
    try {
        block(SupportRepositoryImpl(httpClient = client, appDispatchers = AppDispatchers()))
    } finally { client.close() }
}

private val topicJson = """{"id":1,"title":"Orders & Delivery","slug":"orders-delivery","description":"Track your orders","icon":"package","icon_url":"https://example.test/icons/package.svg"}"""
private val summaryJson = """{"id":1,"title":"Order status","slug":"understand-order-status","summary":"Understand your purchase"}"""
