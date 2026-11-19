package com.nesyou.popli.data.user

import androidx.datastore.core.DataStore
import com.nesyou.popli.data.core.AppDispatchers
import com.nesyou.popli.data.core.exceptions.ApiException
import com.nesyou.popli.data.core.utils.throwOnError
import com.nesyou.popli.data.user.local.models.UserSession
import com.nesyou.popli.data.user.repositories.impl.AuthRepositoryImpl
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
            val content = if (validationFailure) {
                """{"success":false,"error":{"code":"BAD_REQUEST","message":"Validation failed",
                    "details":{"password":["Password is too short"]}}}"""
            } else {
                """{"success":true,"data":{
                    "accessToken":"new-token","refreshToken":"unused","expiresIn":900,
                    "user":{
                        "id":"01KBEXAMPLE2M3N4P5Q6R7STVW","name":"Buyer","email":"buyer@example.test",
                        "emailVerifiedAt":null,"username":"buyer","phoneNumber":"+212612345678",
                        "bio":"Collector","avatarPath":null,"avatarUrl":null,"sellerVerifiedAt":null,
                        "topSellerAt":null,"notificationPreferences":null,"createdAt":null,"updatedAt":null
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
            val auth = AuthRepositoryImpl(httpClient = client, appDispatchers = AppDispatchers(), userSessionDataSource = store)
            assertTrue(auth.login(id = "buyer@example.test", password = "password"))
            assertEquals("new-token", session.value.token)
            val storedSession = Json.encodeToString(session.value)
            val storedUser = Json.parseToJsonElement(storedSession).jsonObject.getValue("user").jsonObject
            assertEquals("01KBEXAMPLE2M3N4P5Q6R7STVW", storedUser.getValue("id").jsonPrimitive.content)
            assertEquals("buyer@example.test", storedUser.getValue("email").jsonPrimitive.content)
            auth.logout()
            assertEquals(UserSession(), session.value)

            expectedPath = "/api/v1/auth/register"
            assertTrue(auth.register(
                email = "buyer@example.test",
                name = "Buyer",
                password = "password",
                passwordConfirmation = "password",
            ))
            assertEquals("new-token", session.value.token)
            assertEquals(storedSession, Json.encodeToString(session.value))

            validationFailure = true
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
            assertEquals(storedSession, Json.encodeToString(session.value))
        } finally {
            client.close()
        }
    }
}
