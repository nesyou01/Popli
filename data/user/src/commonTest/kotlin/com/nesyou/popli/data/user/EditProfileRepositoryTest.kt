package com.nesyou.popli.data.user

import androidx.datastore.core.DataStore
import com.nesyou.popli.data.core.AppDispatchers
import com.nesyou.popli.data.user.local.models.UserSession
import com.nesyou.popli.data.user.repositories.impl.EditProfileRepositoryImpl
import com.nesyou.popli.data.user.responses.ProfileResponse
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.content.TextContent
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class EditProfileRepositoryTest {
    @Test
    fun patchesOnlySuppliedIdentityFieldsAndStoresReturnedProfile() = runBlocking {
        val sessions = MutableStateFlow(signedInSession())
        val client = client { body ->
            assertEquals(
                Json.parseToJsonElement("""{"name":"Updated","username":"updated","email":"updated@example.test"}"""),
                Json.parseToJsonElement(body),
            )
        }
        try {
            val profile = repository(client, sessions).updateProfile(
                name = "Updated", username = "updated", email = "updated@example.test",
            )
            assertEquals("Updated", profile.name)
            assertEquals("updated@example.test", profile.email)
            assertEquals(7L, profile.reviewCount)
            assertEquals(4.6, profile.averageRating)
            assertEquals(null, sessions.value.profile?.emailVerifiedAt)
            assertEquals("Updated", sessions.value.profile?.name)
            assertEquals("access", sessions.value.token)
            assertEquals("refresh", sessions.value.refreshToken)
            assertEquals("original", sessions.value.sessionId)
        } finally {
            client.close()
        }
    }

    @Test
    fun sendsExplicitNullToClearPhoneAndBioWithoutChangingIdentityFields() = runBlocking {
        val client = client { body ->
            assertEquals(
                Json.parseToJsonElement("""{"phoneNumber":null,"bio":null}"""),
                Json.parseToJsonElement(body),
            )
        }
        try {
            val profile = repository(client, MutableStateFlow(signedInSession()))
                .updateProfile(phoneNumber = null, bio = null)
            assertEquals(null, profile.phoneNumber)
            assertEquals(null, profile.bio)
        } finally {
            client.close()
        }
    }

    @Test
    fun sendsContactValuesTogetherWithOptionalIdentityFields() = runBlocking {
        val client = client { body ->
            assertEquals(
                Json.parseToJsonElement("""{"phoneNumber":"+212612345678","bio":"Collector","name":"Updated"}"""),
                Json.parseToJsonElement(body),
            )
        }
        try {
            val profile = repository(client, MutableStateFlow(signedInSession())).updateProfile(
                phoneNumber = "+212612345678", bio = "Collector", name = "Updated",
            )
            assertEquals("Updated", profile.name)
        } finally {
            client.close()
        }
    }

    @Test
    fun doesNotOverwriteSessionAfterLogoutOrAccountReplacement() = runBlocking {
        for (replacement in listOf(
            UserSession(),
            signedInSession().copy(token = "other", sessionId = "other"),
            signedInSession().copy(profile = originalProfile.copy(id = "other-user")),
        )) {
            val sessions = MutableStateFlow(signedInSession())
            val client = client { sessions.value = replacement }
            try {
                repository(client, sessions).updateProfile(name = "Updated")
                assertEquals(replacement, sessions.value)
            } finally {
                client.close()
            }
        }
    }

    @Test
    fun failedUpdatePreservesCachedProfile() = runBlocking {
        val original = signedInSession()
        val sessions = MutableStateFlow(original)
        val client = HttpClient(MockEngine {
            respond(
                """{"success":false,"message":"Username already in use"}""",
                HttpStatusCode.Conflict,
                headersOf(HttpHeaders.ContentType, "application/json"),
            )
        }) {
            expectSuccess = true
            defaultRequest { url("https://example.test/api/v1/") }
            install(ContentNegotiation) { json() }
        }
        try {
            assertFailsWith<ClientRequestException> {
                repository(client, sessions).updateProfile(username = "taken")
            }
            assertEquals(original, sessions.value)
        } finally {
            client.close()
        }
    }

    private fun repository(client: HttpClient, sessions: MutableStateFlow<UserSession>) =
        EditProfileRepositoryImpl(
            httpClient = client,
            appDispatchers = AppDispatchers(),
            authSessionManager = com.nesyou.popli.data.user.session.AuthSessionManager(
                object : DataStore<UserSession> {
                    override val data = sessions
                    override suspend fun updateData(transform: suspend (UserSession) -> UserSession) =
                        transform(sessions.value).also { sessions.value = it }
                }
            ),
        )

    private fun client(onRequest: (String) -> Unit) = HttpClient(MockEngine { request ->
        assertEquals(HttpMethod.Patch, request.method)
        assertEquals("/api/v1/profile", request.url.encodedPath)
        assertEquals("application/json", request.body.contentType?.toString())
        onRequest((request.body as TextContent).text)
        respond(response, headers = headersOf(HttpHeaders.ContentType, "application/json"))
    }) {
        defaultRequest { url("https://example.test/api/v1/") }
        install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
    }

    private fun signedInSession() = UserSession(
        token = "access", refreshToken = "refresh", sessionId = "original", profile = originalProfile,
    )

    private val originalProfile = Json.decodeFromString<ProfileResponse>(
        """{"id":"user-id","name":"Original","email":"original@example.test","emailVerifiedAt":"2026-11-01T00:00:00Z","username":"original","phoneNumber":"+212600000000","bio":"Old bio","avatarUrl":null,"isVerifiedSeller":false,"isTopSeller":false,"notificationPreferences":null,"createdAt":null,"updatedAt":null}"""
    )

    private val response =
        """{"success":true,"data":{"id":"user-id","name":"Updated","email":"updated@example.test","emailVerifiedAt":null,"username":"updated","phoneNumber":null,"bio":null,"avatarUrl":null,"isVerifiedSeller":false,"isTopSeller":false,"notificationPreferences":null,"itemsForSaleCount":6,"soldAuctionCount":2,"reviewCount":7,"averageRating":4.6,"createdAt":null,"updatedAt":null}}"""
}
