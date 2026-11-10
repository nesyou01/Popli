package com.nesyou.popli.data.user

import androidx.datastore.core.DataStore
import com.nesyou.popli.data.core.AppDispatchers
import com.nesyou.popli.data.user.local.models.UserSession
import com.nesyou.popli.data.user.repositories.impl.EditProfileRepositoryImpl
import com.nesyou.popli.domain.user.repositories.EditProfileRepository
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
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.yield
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.encodeToJsonElement
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

class EditProfileRepositoryTest {
    @Test
    fun observesStoredUserUpdatesAndRemovalWithoutHttpRequests() = runBlocking {
        withRepository({ error("Observing stored user must not send HTTP requests") }) { repository, session ->
            val names = mutableListOf<String?>()
            val observer = launch(start = CoroutineStart.UNDISPATCHED) {
                repository.observeStoredUser().map { it?.name }.take(3).toList(names)
            }
            session.value = session.value.copy(user = profileTestJson.decodeFromString(userJson))
            yield()
            session.value = session.value.copy(user = null)
            observer.join()
            assertEquals(listOf(null, "Buyer", null), names)
        }
    }

    @Test
    fun readsStoredUserWithoutRequestingProfile() = runBlocking {
        withRepository({ error("Reading stored user must not send HTTP requests") }) { repository, session ->
            assertNull(repository.getStoredUser())
            session.value = session.value.copy(user = profileTestJson.decodeFromString(userJson))
            val user = repository.getStoredUser()
            assertEquals(9L, user?.id)
            assertEquals("Buyer", user?.name)
            assertEquals("+212612345678", user?.phoneNumber)
            assertEquals("Sneaker collector", user?.bio)
            assertEquals("token", session.value.token)
        }
    }

    @Test
    fun loadsPhoneAndBioIntoProfileAndSession() = runBlocking {
        withRepository({ request ->
            assertEquals(HttpMethod.Get, request.method)
            assertEquals("/api/v1/profile", request.url.encodedPath)
            """{"user":$profileJson,"unread_notification_count":2,"cart_item_count":3}"""
        }) { repository, session ->
            val user = repository.getProfile().user.user
            val saved = Json.encodeToJsonElement(session.value.user).jsonObject
            assertEquals("+212612345678", saved["phone_number"]?.jsonPrimitive?.content)
            assertEquals("Sneaker collector", saved["bio"]?.jsonPrimitive?.content)
            assertEquals("+212612345678", user.phoneNumber)
            assertEquals("Sneaker collector", user.bio)
        }
    }

    @Test
    fun updatesAllProfileFieldsAndPersistsReturnedUser() = runBlocking {
        withRepository({ request ->
            assertEquals(HttpMethod.Put, request.method)
            assertEquals("/api/v1/profile", request.url.encodedPath)
            val body = Json.parseToJsonElement((request.body as TextContent).text).jsonObject
            assertEquals(Json.parseToJsonElement("""{"name":"Buyer","username":"buyer","email":"buyer@example.test","phone_number":"+212612345678","bio":"Sneaker collector"}"""), body)
            """{"user":$userJson}"""
        }) { repository, session ->
            val editor: EditProfileRepository = repository
            val user = editor.updateProfile(name = "Buyer", username = "buyer", email = "buyer@example.test", phoneNumber = "+212612345678", bio = "Sneaker collector")
            assertEquals("+212612345678", user.phoneNumber)
            assertEquals("Sneaker collector", user.bio)
            assertEquals("token", session.value.token)
            assertEquals(user.phoneNumber, session.value.user?.phoneNumber)
            assertEquals(user.bio, session.value.user?.bio)
        }
    }

    @Test
    fun explicitlyClearsNullableDetailsWithoutSendingUnchangedFields() = runBlocking {
        withRepository({ request ->
            val body = Json.parseToJsonElement((request.body as TextContent).text)
            assertEquals(Json.parseToJsonElement("""{"phone_number":null,"bio":null}"""), body)
            """{"user":${userJson.replace("\"+212612345678\"", "null").replace("\"Sneaker collector\"", "null")}}"""
        }) { repository, session ->
            val user = repository.updateProfile(phoneNumber = null, bio = null)
            assertNull(user.phoneNumber)
            assertNull(user.bio)
            assertNull(session.value.user?.phoneNumber)
        }
    }

    @Test
    fun legacyUpdateDoesNotClearPhoneOrBio() = runBlocking {
        withRepository({ request ->
            val body = Json.parseToJsonElement((request.body as TextContent).text)
            assertEquals(Json.parseToJsonElement("""{"name":"Buyer"}"""), body)
            """{"user":$userJson}"""
        }) { repository, _ -> repository.updateProfile(name = "Buyer") }
    }

    @Test
    fun changesPasswordWithDocumentedPayloadWithoutChangingSession() = runBlocking {
        withRepository({ request ->
            assertEquals(HttpMethod.Put, request.method)
            assertEquals("/api/v1/profile/password", request.url.encodedPath)
            val body = Json.parseToJsonElement((request.body as TextContent).text)
            assertEquals(Json.parseToJsonElement("""{"current_password":"old-password","password":"new-password","password_confirmation":"new-password"}"""), body)
            "null"
        }) { repository, session ->
            val before = session.value
            repository.updatePassword("old-password", "new-password", "new-password")
            assertEquals(before, session.value)
        }
    }

    @Test
    fun uploadsAvatarAsMultipartAndSavesReturnedUser() = runBlocking {
        withRepository({ request ->
            assertEquals(HttpMethod.Post, request.method)
            assertEquals("/api/v1/profile/avatar", request.url.encodedPath)
            assertTrue(request.body.contentType.toString().startsWith("multipart/form-data;"))
            """{"user":$userJson}"""
        }) { repository, session ->
            val user = repository.uploadAvatar(byteArrayOf(1, 2, 3), "avatar.png", "image/png")
            assertEquals(9L, user.id)
            assertEquals("Sneaker collector", session.value.user?.bio)
            assertEquals("token", session.value.token)
        }
    }

    @Test
    fun restoresOlderSessionsWithoutPhoneAndBio() {
        val session = Json.decodeFromString<UserSession>("""{"token":"token","user":{"id":9,"name":"Buyer"}}""")
        assertNull(session.user?.phoneNumber)
        assertNull(session.user?.bio)
    }

    @Test
    fun failedUpdateDoesNotChangeSession() = runBlocking {
        for (status in listOf(HttpStatusCode.Unauthorized, HttpStatusCode.UnprocessableEntity)) {
            withRepository({ "null" }, status) { repository, session ->
                val before = session.value
                assertFailsWith<ClientRequestException> { repository.updateProfile(phoneNumber = null, bio = null) }
                assertEquals(before, session.value)
            }
        }
    }
}

private suspend fun withRepository(
    response: (io.ktor.client.request.HttpRequestData) -> String,
    status: HttpStatusCode = HttpStatusCode.OK,
    block: suspend (EditProfileRepositoryImpl, MutableStateFlow<UserSession>) -> Unit,
) {
    val session = MutableStateFlow(UserSession(token = "token"))
    val client = HttpClient(MockEngine { request ->
        respond("""{"success":${status == HttpStatusCode.OK},"message":"Profile","data":${response(request)}}""", status, headersOf(HttpHeaders.ContentType, "application/json"))
    }) {
        expectSuccess = true
        defaultRequest { url("https://example.test/api/v1/"); contentType(ContentType.Application.Json) }
        install(ContentNegotiation) { json(profileTestJson) }
    }
    try {
        block(EditProfileRepositoryImpl(client, AppDispatchers(), object : DataStore<UserSession> {
            override val data = session
            override suspend fun updateData(transform: suspend (UserSession) -> UserSession): UserSession =
                transform(session.value).also { session.value = it }
        }), session)
    } finally { client.close() }
}

private val userJson = """{"id":9,"name":"Buyer","username":"buyer","email":"buyer@example.test","phone_number":"+212612345678","bio":"Sneaker collector","avatar_url":null,"email_verified_at":null,"created_at":null,"updated_at":null,"roles":[],"capabilities":{"can_create_listing":false,"can_moderate_reels":false,"can_manage_roles":false}}"""
private val profileJson = userJson.dropLast(1) + """, "is_verified":false,"is_top_seller":false,"rating":null,"review_count":0,"items_for_sale_count":0,"items_sold_count":0,"followers_count":0,"following_count":0}"""

private val profileTestJson = Json { ignoreUnknownKeys = true }
