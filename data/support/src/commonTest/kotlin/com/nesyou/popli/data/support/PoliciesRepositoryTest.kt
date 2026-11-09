package com.nesyou.popli.data.support

import com.nesyou.popli.data.core.AppDispatchers
import com.nesyou.popli.data.support.repositories.PoliciesRepositoryImpl
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.ClientRequestException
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

class PoliciesRepositoryTest {
    @Test
    fun loadsOrderedPolicySummariesWithMetadataAndNullableEffectiveDate() = runBlocking {
        withPoliciesRepository(response = { request ->
            assertEquals(HttpMethod.Get, request.method)
            assertEquals("/api/v1/policies", request.url.encodedPath)
            """[$policyJson,${policyJson.replace("42", "43").replace("null", "\"2026-11-01T00:00:00+00:00\"")}]"""
        }) { repository ->
            val policies = repository.getPolicies()
            assertEquals(listOf(42L, 43L), policies.map { it.id })
            val policy = policies.first()
            assertEquals("Privacy policy", policy.title)
            assertEquals("privacy-policy", policy.slug)
            assertEquals("How we handle your data", policy.description)
            assertEquals("shield", policy.icon)
            assertEquals("https://example.test/shield.svg", policy.iconUrl)
            assertNull(policy.effectiveAt)
            assertEquals("2026-11-01T00:00:00+00:00", policies.last().effectiveAt)
        }
    }

    @Test
    fun preservesEmptyPolicyList() = runBlocking {
        withPoliciesRepository(response = { "[]" }) { repository ->
            assertTrue(repository.getPolicies().isEmpty())
        }
    }

    @Test
    fun loadsDetailsByNumericIdAndPreservesHtmlAndDates() = runBlocking {
        withPoliciesRepository(response = { request ->
            assertEquals(HttpMethod.Get, request.method)
            assertEquals("/api/v1/policies/42", request.url.encodedPath)
            policyJson.dropLast(1) + ""","body":"<h2>Privacy</h2><p>Your data &amp; rights.</p>","body_format":"html","updated_at":"2026-11-09T10:00:00+00:00"}"""
        }) { repository ->
            val details = repository.getPolicy(id = 42L)
            assertEquals(42L, details.policy.id)
            assertEquals("privacy-policy", details.policy.slug)
            assertNull(details.policy.effectiveAt)
            assertEquals("<h2>Privacy</h2><p>Your data &amp; rights.</p>", details.body)
            assertEquals("html", details.bodyFormat)
            assertEquals("2026-11-09T10:00:00+00:00", details.updatedAt)
        }
    }

    @Test
    fun preservesEmptyBodyAndNullableUpdateDate() = runBlocking {
        withPoliciesRepository(response = {
            policyJson.dropLast(1) + ""","body":"","body_format":"html","updated_at":null}"""
        }) { repository ->
            val details = repository.getPolicy(id = 42L)
            assertEquals("", details.body)
            assertNull(details.updatedAt)
        }
    }

    @Test
    fun propagatesAuthenticationAndNotFoundErrors() = runBlocking {
        for (status in listOf(HttpStatusCode.Unauthorized, HttpStatusCode.NotFound)) {
            withPoliciesRepository(response = { "null" }, status = status) { repository ->
                assertEquals(status, assertFailsWith<ClientRequestException> { repository.getPolicies() }.response.status)
                assertEquals(status, assertFailsWith<ClientRequestException> { repository.getPolicy(id = 42L) }.response.status)
            }
        }
    }

    @Test
    fun rejectsMissingDataAndIncompleteDetails() = runBlocking {
        withPoliciesRepository(response = { "null" }) { repository ->
            assertFailsWith<IllegalArgumentException> { repository.getPolicies() }
            assertFailsWith<IllegalArgumentException> { repository.getPolicy(id = 42L) }
        }
        withPoliciesRepository(response = { policyJson }) { repository ->
            assertFailsWith<JsonConvertException> { repository.getPolicy(id = 42L) }
        }
    }

    @Test
    fun propagatesCancellation() = runBlocking {
        withPoliciesRepository(response = { throw CancellationException("Cancelled") }) { repository ->
            assertFailsWith<CancellationException> { repository.getPolicies() }
            assertFailsWith<CancellationException> { repository.getPolicy(id = 42L) }
        }
    }
}

private suspend fun withPoliciesRepository(
    response: (io.ktor.client.request.HttpRequestData) -> String,
    status: HttpStatusCode = HttpStatusCode.OK,
    block: suspend (PoliciesRepositoryImpl) -> Unit,
) {
    val client = HttpClient(MockEngine { request ->
        respond(
            content = """{"success":${status == HttpStatusCode.OK},"message":"Policies","data":${response(request)}}""",
            status = status,
            headers = headersOf(HttpHeaders.ContentType, "application/json"),
        )
    }) {
        expectSuccess = true
        defaultRequest { url("https://example.test/api/v1/") }
        install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
    }
    try {
        block(PoliciesRepositoryImpl(httpClient = client, appDispatchers = AppDispatchers()))
    } finally {
        client.close()
    }
}

private val policyJson = """{"id":42,"title":"Privacy policy","slug":"privacy-policy","description":"How we handle your data","icon":"shield","icon_url":"https://example.test/shield.svg","effective_at":null}"""
