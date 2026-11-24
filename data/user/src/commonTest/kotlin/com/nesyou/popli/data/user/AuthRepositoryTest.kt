package com.nesyou.popli.data.user

import androidx.datastore.core.DataStore
import com.nesyou.popli.data.core.AppDispatchers
import com.nesyou.popli.data.core.exceptions.ApiException
import com.nesyou.popli.data.core.utils.throwOnError
import com.nesyou.popli.data.user.local.models.UserSession
import com.nesyou.popli.data.user.repositories.impl.AuthRepositoryImpl
import com.nesyou.popli.data.user.repositories.impl.ProfileRepositoryImpl
import com.nesyou.popli.data.user.session.AuthSessionManager
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.HttpResponseValidator
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.content.OutgoingContent
import io.ktor.http.contentType
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AuthRepositoryTest {
    @Test
    fun loginAndRegistrationStoreNestUserAndLogoutClearsSession() = runBlocking {
        val session = MutableStateFlow(UserSession())
        val store = object : DataStore<UserSession> {
            override val data = session
            override suspend fun updateData(transform: suspend (UserSession) -> UserSession): UserSession =
                transform(session.value).also { session.value = it }
        }
        var validationFailure = false
        var expectedPath = "/api/v1/auth/login"
        val client = HttpClient(MockEngine { request ->
            assertEquals(HttpMethod.Post, request.method)
            assertEquals(expectedPath, request.url.encodedPath)
            if (expectedPath.endsWith("/logout")) {
                val body = (request.body as OutgoingContent.ByteArrayContent).bytes().decodeToString()
                assertEquals("""{"refreshToken":"mobile-refresh"}""", body)
                return@MockEngine respond(content = "", status = HttpStatusCode.NoContent)
            }
            val content = if (validationFailure) {
                """{"success":false,"error":{"code":"BAD_REQUEST","message":"Validation failed",
                    "details":{"password":["Password is too short"]}}}"""
            } else {
                """{"success":true,"data":{
                    "accessToken":"new-token","refreshToken":"mobile-refresh","expiresIn":900,
                    "user":{
                        "id":"01KBEXAMPLE2M3N4P5Q6R7STVW","name":"Buyer","email":"buyer@example.test",
                        "emailVerifiedAt":null,"username":"buyer","phoneNumber":"+212612345678",
                        "bio":"Collector","avatarUrl":null,"isVerifiedSeller":false,
                        "isTopSeller":false,"notificationPreferences":null,"createdAt":null,"updatedAt":null
                    }
                }}"""
            }
            respond(
                content = content,
                status = if (validationFailure) HttpStatusCode.BadRequest else HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json"),
            )
        }) {
            defaultRequest {
                url("https://example.test/api/v1/")
                contentType(ContentType.Application.Json)
            }
            install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
            HttpResponseValidator { validateResponse { it.throwOnError() } }
        }
        try {
            val auth = AuthRepositoryImpl(httpClient = client, appDispatchers = AppDispatchers(), sessionManager = AuthSessionManager(store))
            assertTrue(auth.login(id = "buyer@example.test", password = "password"))
            assertEquals("new-token", session.value.token)
            val profiles = ProfileRepositoryImpl(
                httpClient = client,
                appDispatchers = AppDispatchers(),
                userSessionDataSource = store,
                authSessionManager = com.nesyou.popli.data.user.session.AuthSessionManager(store),
            )
            val storedProfile = profiles.getStoredProfile()
            assertEquals("Buyer", storedProfile?.name)
            assertEquals("buyer", storedProfile?.username)
            assertEquals("Collector", storedProfile?.bio)
            assertEquals("01KBEXAMPLE2M3N4P5Q6R7STVW", storedProfile?.id)
            val storedSession = Json.encodeToString(session.value)
            assertEquals(
                "mobile-refresh",
                Json.parseToJsonElement(storedSession).jsonObject.getValue("refreshToken").jsonPrimitive.content,
            )
            val storedProfileJson = Json.parseToJsonElement(storedSession).jsonObject.getValue("profile").jsonObject
            assertEquals("01KBEXAMPLE2M3N4P5Q6R7STVW", storedProfileJson.getValue("id").jsonPrimitive.content)
            assertEquals("buyer@example.test", storedProfileJson.getValue("email").jsonPrimitive.content)
            expectedPath = "/api/v1/auth/logout"
            auth.logout()
            assertEquals(UserSession(), session.value)
            assertNull(profiles.getStoredProfile())

            expectedPath = "/api/v1/auth/register"
            assertTrue(auth.register(
                email = "buyer@example.test",
                name = "Buyer",
                password = "password",
                passwordConfirmation = "password",
            ))
            assertEquals("new-token", session.value.token)
            assertEquals(Json.decodeFromString<UserSession>(storedSession).copy(sessionId = null), session.value.copy(sessionId = null))

            validationFailure = true
            val registeredSession = session.value
            val error = assertFailsWith<ApiException> {
                auth.register(
                    email = "buyer@example.test",
                    name = "Buyer",
                    password = "short",
                    passwordConfirmation = "short",
                )
            }
            assertEquals("Validation failed", error.message)
            assertEquals(
                "Password is too short",
                error.details?.jsonObject?.getValue("password")?.jsonArray?.single()?.jsonPrimitive?.content,
            )
            assertEquals(registeredSession, session.value)
        } finally {
            client.close()
        }
    }
}
