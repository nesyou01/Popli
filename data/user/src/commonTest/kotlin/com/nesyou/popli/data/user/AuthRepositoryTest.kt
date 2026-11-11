package com.nesyou.popli.data.user

import androidx.datastore.core.DataStore
import com.nesyou.popli.data.core.AppDispatchers
import com.nesyou.popli.data.user.local.models.UserSession
import com.nesyou.popli.data.user.repositories.impl.AuthRepositoryImpl
import com.nesyou.popli.data.user.repositories.impl.ProfileRepositoryImpl
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.contentType
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.encodeToJsonElement
import kotlinx.serialization.json.jsonObject
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class AuthRepositoryTest {
    @Test
    fun loginAndRegistrationStoreAccountAndProfileAndLogoutClearsSession() = runBlocking {
        val session = MutableStateFlow(UserSession())
        val store = object : DataStore<UserSession> {
            override val data = session
            override suspend fun updateData(transform: suspend (UserSession) -> UserSession): UserSession =
                transform(session.value).also { session.value = it }
        }
        var expectedPath = "/api/v1/auth/login"
        val client = HttpClient(MockEngine { request ->
            assertEquals(HttpMethod.Post, request.method)
            assertEquals(expectedPath, request.url.encodedPath)
            respond(
                content = """{
                    "success":true,"message":"Signed in","data":{
                        "token":"new-token",
                        "user":{
                            "id":9,"phone_number":"+212612345678","email":"buyer@example.test","email_verified_at":null,
                            "roles":["seller"],
                            "capabilities":{"can_create_listing":true,"can_moderate_reels":false,"can_manage_roles":false}
                        },
                        "profile":{
                            "id":9,"name":"Buyer","username":"buyer","avatar_url":null,"bio":"Collector",
                            "created_at":null,"updated_at":null,"is_verified":true,"is_top_seller":false,
                            "rating":4.8,"review_count":12,"items_for_sale_count":3,"items_sold_count":7,
                            "followers_count":42,"following_count":9
                        }
                    }
                }""",
                headers = headersOf(HttpHeaders.ContentType, "application/json"),
            )
        }) {
            defaultRequest {
                url("https://example.test/api/v1/")
                contentType(ContentType.Application.Json)
            }
            install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
        }
        try {
            val auth = AuthRepositoryImpl(httpClient = client, appDispatchers = AppDispatchers(), userSessionDataSource = store)
            val profiles = ProfileRepositoryImpl(httpClient = client, appDispatchers = AppDispatchers(), userSessionDataSource = store)
            assertTrue(auth.login(id = "buyer@example.test", password = "password"))
            assertEquals("new-token", session.value.token)
            assertEquals(9L, session.value.profile?.user?.id)
            assertEquals("Buyer", profiles.getStoredUser()?.name)
            assertEquals("buyer@example.test", profiles.getStoredUser()?.email)
            assertEquals("+212612345678", profiles.getStoredUser()?.phoneNumber)
            assertEquals(listOf("seller"), session.value.profile?.user?.roles)
            assertEquals(true, session.value.profile?.user?.capabilities?.canCreateListing)
            assertEquals(42L, profiles.observeStoredProfile().first()?.user?.followersCount)
            assertEquals("Collector", profiles.getStoredUser()?.bio)
            assertEquals(setOf("token", "profile"), Json.encodeToJsonElement(session.value).jsonObject.keys)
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
            assertEquals("Buyer", profiles.getStoredUser()?.name)
            assertEquals(42L, profiles.observeStoredProfile().first()?.user?.followersCount)
        } finally {
            client.close()
        }
    }
}
