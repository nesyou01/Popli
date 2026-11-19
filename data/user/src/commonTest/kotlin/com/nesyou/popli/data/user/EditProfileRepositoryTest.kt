package com.nesyou.popli.data.user

import androidx.datastore.core.DataStore
import com.nesyou.popli.data.core.AppDispatchers
import com.nesyou.popli.data.user.local.models.UserSession
import com.nesyou.popli.data.user.repositories.impl.EditProfileRepositoryImpl
import com.nesyou.popli.data.user.repositories.impl.ProfileRepositoryImpl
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
import kotlinx.coroutines.flow.first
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
        withRepository({ error("Observing stored user must not send HTTP requests") }) { _, session, profileRepository ->
            session.value = session.value.copy(profile = null)
            val names = mutableListOf<String?>()
            val observer = launch(start = CoroutineStart.UNDISPATCHED) {
                profileRepository.observeStoredUser().map { it?.name }.take(3).toList(names)
            }
            session.value = session.value.copy(profile = profileTestJson.decodeFromString(overviewJson))
            yield()
            session.value = session.value.copy(profile = null)
            observer.join()
            assertEquals(listOf(null, "Buyer", null), names)
        }
    }

    @Test
    fun readsStoredUserWithoutRequestingProfile() = runBlocking {
        withRepository({ error("Reading stored user must not send HTTP requests") }) { _, session, profileRepository ->
            session.value = session.value.copy(profile = null)
            assertNull(profileRepository.getStoredUser())
            session.value = session.value.copy(profile = profileTestJson.decodeFromString(overviewJson))
            val user = profileRepository.getStoredUser()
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
            overviewJson
        }) { _, session, profileRepository ->
            val user = profileRepository.getProfile().user.user
            val stored = Json.encodeToJsonElement(session.value).jsonObject
            assertNull(stored["user"])
            val overview = stored["profile"]!!.jsonObject
            assertEquals("2", overview["unread_notification_count"]?.jsonPrimitive?.content)
            assertEquals("3", overview["cart_item_count"]?.jsonPrimitive?.content)
            assertEquals(listOf("seller"), session.value.profile?.user?.roles)
            assertEquals(true, session.value.profile?.user?.capabilities?.canCreateListing)
            val savedProfile = overview["profile"]!!.jsonObject
            assertEquals("01ARZ3NDEKTSV4RRFFQ69G5FAV", savedProfile["id"]?.jsonPrimitive?.content)
            assertEquals("+212612345678", savedProfile["phoneNumber"]?.jsonPrimitive?.content)
            assertEquals("Sneaker collector", savedProfile["bio"]?.jsonPrimitive?.content)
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
            """{"user":$userJson,"profile":$profileJson}"""
        }) { repository, session, profileRepository ->
            val editor: EditProfileRepository = repository
            val user = editor.updateProfile(name = "Buyer", username = "buyer", email = "buyer@example.test", phoneNumber = "+212612345678", bio = "Sneaker collector")
            assertEquals("+212612345678", user.phoneNumber)
            assertEquals("Sneaker collector", user.bio)
            assertEquals("token", session.value.token)
            assertEquals(user.phoneNumber, profileRepository.getStoredUser()?.phoneNumber)
            assertEquals(user.bio, session.value.profile?.profile?.bio)
        }
    }

    @Test
    fun explicitlyClearsNullableDetailsWithoutSendingUnchangedFields() = runBlocking {
        withRepository({ request ->
            val body = Json.parseToJsonElement((request.body as TextContent).text)
            assertEquals(Json.parseToJsonElement("""{"phone_number":null,"bio":null}"""), body)
            """{"user":$userJson,"profile":${profileJson.replace("\"+212612345678\"", "null").replace("\"Sneaker collector\"", "null")}}"""
        }) { repository, _, profileRepository ->
            val user = repository.updateProfile(phoneNumber = null, bio = null)
            assertNull(user.phoneNumber)
            assertNull(user.bio)
            assertNull(profileRepository.getStoredUser()?.phoneNumber)
        }
    }

    @Test
    fun updatingNameDoesNotClearPhoneOrBio() = runBlocking {
        withRepository({ request ->
            val body = Json.parseToJsonElement((request.body as TextContent).text)
            assertEquals(Json.parseToJsonElement("""{"name":"Buyer"}"""), body)
            """{"user":$userJson,"profile":$profileJson}"""
        }) { repository, _, _ -> repository.updateProfile(name = "Buyer") }
    }

    @Test
    fun changesPasswordWithDocumentedPayloadWithoutChangingSession() = runBlocking {
        withRepository({ request ->
            assertEquals(HttpMethod.Put, request.method)
            assertEquals("/api/v1/profile/password", request.url.encodedPath)
            val body = Json.parseToJsonElement((request.body as TextContent).text)
            assertEquals(Json.parseToJsonElement("""{"current_password":"old-password","password":"new-password","password_confirmation":"new-password"}"""), body)
            "null"
        }) { repository, session, _ ->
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
            """{"user":$userJson,"profile":$profileJson}"""
        }) { repository, session, _ ->
            val user = repository.uploadAvatar(byteArrayOf(1, 2, 3), "avatar.png", "image/png")
            assertEquals(9L, user.id)
            assertEquals("Sneaker collector", session.value.profile?.profile?.bio)
            assertEquals("token", session.value.token)
        }
    }

    @Test
    fun readsFullStoredProfileAndAppliesReturnedProfileAfterEditing() = runBlocking {
        withRepository({ request ->
            assertEquals(HttpMethod.Put, request.method)
            """{"user":$userJson,"profile":$profileJson}"""
        }) { repository, session, profileRepository ->
            session.value = session.value.copy(
                profile = profileTestJson.decodeFromString(
                    """{"user":$userJson,"profile":${profileJson.replace("\"topSellerAt\":null", "\"topSellerAt\":\"2026-11-19T12:00:00Z\"")},"unread_notification_count":2,"cart_item_count":3}"""
                ),
            )
            val restored = Json.decodeFromString<UserSession>(Json.encodeToString(session.value))
            assertEquals(session.value, restored)
            val before = profileRepository.observeStoredProfile().first()
            assertEquals(true, before?.user?.isTopSeller)
            assertEquals(true, before?.user?.isVerified)
            assertEquals(2L, before?.unreadNotificationCount)
            repository.updateProfile(name = "Buyer")
            val after = profileRepository.observeStoredProfile().first()
            assertEquals("Buyer", after?.user?.user?.name)
            assertEquals("Sneaker collector", after?.user?.user?.bio)
            assertEquals(false, after?.user?.isTopSeller)
            assertEquals(0L, after?.user?.followersCount)
            assertEquals(3L, after?.cartItemCount)
        }
    }

    @Test
    fun observesProfileRemovalWithoutFetchingProfile() = runBlocking {
        withRepository({ error("Stored profile must not request HTTP") }) { _, session, profileRepository ->
            assertEquals("Buyer", profileRepository.observeStoredProfile().first()?.user?.user?.name)
            session.value = UserSession()
            assertNull(profileRepository.observeStoredProfile().first())
        }
    }

    @Test
    fun failedUpdateDoesNotChangeSession() = runBlocking {
        for (status in listOf(HttpStatusCode.Unauthorized, HttpStatusCode.UnprocessableEntity)) {
            withRepository({ "null" }, status) { repository, session, _ ->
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
    block: suspend (EditProfileRepositoryImpl, MutableStateFlow<UserSession>, ProfileRepositoryImpl) -> Unit,
) {
    val session = MutableStateFlow(
        UserSession(token = "token", profile = profileTestJson.decodeFromString(overviewJson))
    )
    val client = HttpClient(MockEngine { request ->
        respond("""{"success":${status == HttpStatusCode.OK},"message":"Profile","data":${response(request)}}""", status, headersOf(HttpHeaders.ContentType, "application/json"))
    }) {
        expectSuccess = true
        defaultRequest { url("https://example.test/api/v1/"); contentType(ContentType.Application.Json) }
        install(ContentNegotiation) { json(profileTestJson) }
    }
    try {
        val store = object : DataStore<UserSession> {
            override val data = session
            override suspend fun updateData(transform: suspend (UserSession) -> UserSession): UserSession =
                transform(session.value).also { session.value = it }
        }
        block(
            EditProfileRepositoryImpl(httpClient = client, appDispatchers = AppDispatchers(), userSessionDataSource = store),
            session,
            ProfileRepositoryImpl(httpClient = client, appDispatchers = AppDispatchers(), userSessionDataSource = store),
        )
    } finally { client.close() }
}

private val userJson = """{"id":9,"roles":["seller"],"capabilities":{"can_create_listing":true,"can_moderate_reels":false,"can_manage_roles":false}}"""
private val profileJson = """{
    "id":"01ARZ3NDEKTSV4RRFFQ69G5FAV",
    "email":"buyer@example.test",
    "name":"Buyer",
    "phoneNumber":"+212612345678",
    "emailVerifiedAt":null,
    "username":"buyer",
    "avatarPath":null,
    "avatarUrl":null,
    "bio":"Sneaker collector",
    "createdAt":null,
    "updatedAt":null,
    "sellerVerifiedAt":"2026-11-19T09:00:00Z",
    "topSellerAt":null,
    "notificationPreferences":null
}"""
private val overviewJson = """{"user":$userJson,"profile":$profileJson,"unread_notification_count":2,"cart_item_count":3}"""
private val profileTestJson = Json { ignoreUnknownKeys = true }
