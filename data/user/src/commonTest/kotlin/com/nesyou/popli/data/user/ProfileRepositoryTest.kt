package com.nesyou.popli.data.user

import androidx.datastore.core.DataStore
import com.nesyou.popli.data.core.AppDispatchers
import com.nesyou.popli.data.user.local.models.UserSession
import com.nesyou.popli.data.user.repositories.impl.ProfileRepositoryImpl
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals

class ProfileRepositoryTest {
    @Test
    fun fetchesCurrentUserAndStoresTheSameUserReturnedAtLogin() = runBlocking {
        val sessions = MutableStateFlow(UserSession(token = "access", refreshToken = "refresh"))
        val store = object : DataStore<UserSession> {
            override val data = sessions
            override suspend fun updateData(transform: suspend (UserSession) -> UserSession) =
                transform(sessions.value).also { sessions.value = it }
        }
        var replacementSession: UserSession? = null
        var reviewCount = 7L
        var averageRating: Double? = 4.6
        val client = HttpClient(MockEngine { request ->
            assertEquals(HttpMethod.Get, request.method)
            assertEquals("/api/v1/profile", request.url.encodedPath)
            replacementSession?.let { sessions.value = it }
            respond(
                content = """{"success":true,"data":{"itemsForSaleCount":6,"soldAuctionCount":2,"reviewCount":$reviewCount,"averageRating":$averageRating,"id":"01KBEXAMPLE2M3N4P5Q6R7STVW","name":"Buyer","email":"buyer@example.test","emailVerifiedAt":null,"username":"buyer","phoneNumber":"+212612345678","bio":"Collector","avatarUrl":"https://example.test/avatar.jpg","isVerifiedSeller":true,"isTopSeller":true,"notificationPreferences":{"bids":true},"createdAt":null,"updatedAt":null}}""",
                headers = headersOf(HttpHeaders.ContentType, "application/json"),
            )
        }) {
            defaultRequest { url("https://example.test/api/v1/") }
            install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
        }
        try {
            val repository = ProfileRepositoryImpl(
                httpClient = client,
                appDispatchers = AppDispatchers(),
                userSessionDataSource = store,
                authSessionManager = com.nesyou.popli.data.user.session.AuthSessionManager(store),
            )
            repository.getProfile()
            val profile = repository.getStoredProfile()
            assertEquals("01KBEXAMPLE2M3N4P5Q6R7STVW", profile?.id)
            assertEquals("Buyer", profile?.name)
            assertEquals(6L, profile?.itemsForSaleCount)
            assertEquals(2L, profile?.soldAuctionCount)
            assertEquals(7L, profile?.reviewCount)
            assertEquals(4.6, profile?.averageRating)
            assertEquals(true, profile?.isVerifiedSeller)
            assertEquals(true, profile?.isTopSeller)
            assertEquals(mapOf("bids" to true), profile?.notificationPreferences)
            assertEquals("Collector", profile?.bio)
            assertEquals("https://example.test/avatar.jpg", profile?.avatarUrl)
            assertEquals("access", sessions.value.token)
            assertEquals("refresh", sessions.value.refreshToken)
            reviewCount = 0
            averageRating = null
            val unratedProfile = repository.getProfile()
            assertEquals(0L, unratedProfile.reviewCount)
            assertEquals(null, unratedProfile.averageRating)
            assertEquals(unratedProfile, repository.getStoredProfile())
            for (replacement in listOf(UserSession(), UserSession(token = "other-access", sessionId = "other-session"))) {
                sessions.value = UserSession(token = "access", sessionId = "original-session")
                replacementSession = replacement
                repository.getProfile()
                assertEquals(replacement, sessions.value)
            }
        } finally {
            client.close()
        }
    }
}
