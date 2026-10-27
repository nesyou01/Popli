package com.nesyou.popli.data.notifications.repositories

import com.nesyou.popli.data.core.AppDispatchers
import com.nesyou.popli.data.core.auth.AuthDataSource
import com.nesyou.popli.data.core.mappers.toDomain
import com.nesyou.popli.data.core.responses.Api
import com.nesyou.popli.data.core.responses.PageResponse
import com.nesyou.popli.data.notifications.mappers.toDomain
import com.nesyou.popli.data.notifications.requests.NotificationPreferencesRequest
import com.nesyou.popli.data.notifications.responses.MarkAllReadResponse
import com.nesyou.popli.data.notifications.responses.NotificationPreferencesResponse
import com.nesyou.popli.data.notifications.responses.NotificationResponse
import com.nesyou.popli.domain.models.Page
import com.nesyou.popli.domain.notifications.models.Notification
import com.nesyou.popli.domain.notifications.models.NotificationCategory
import com.nesyou.popli.domain.notifications.models.NotificationPreferences
import com.nesyou.popli.domain.notifications.repositories.NotificationsRepository
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.patch
import io.ktor.client.request.setBody
import io.ktor.http.appendPathSegments
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.JsonElement
import me.tatarka.inject.annotations.Inject

@Inject
class NotificationsRepositoryImpl(
    private val httpClient: HttpClient,
    private val appDispatchers: AppDispatchers,
    private val authDataSource: AuthDataSource,
) : NotificationsRepository {

    override suspend fun getNotifications(
        category: NotificationCategory,
        unreadOnly: Boolean,
        page: Int,
        perPage: Int
    ): Page<Notification> =
        withContext(appDispatchers.io) {
            val body = getResponse<PageResponse<NotificationResponse>>(path = "notifications") {
                parameter(key = "category", value = category.value)
                parameter(key = "unread_only", value = if (unreadOnly) 1 else 0)
                parameter(key = "page", value = page)
                parameter(key = "per_page", value = perPage)
            }

            body.toDomain(NotificationResponse::toDomain)
        }

    override suspend fun markAsRead(id: String): Unit =
        withContext(appDispatchers.io) {
            val body = patchResponse<Api<JsonElement>>(path = "notifications") {
                url { appendPathSegments(id, "read") }
            }

            check(body.success) { body.message }
        }

    override suspend fun markAllAsRead(): Long =
        withContext(appDispatchers.io) {
            val body = patchResponse<Api<MarkAllReadResponse>>(path = "notifications/read-all")

            check(body.success) { body.message }
            body.data?.updatedCount ?: error("Missing mark-all-read data")
        }

    override suspend fun getPreferences(): NotificationPreferences =
        withContext(appDispatchers.io) {
            val body =
                getResponse<Api<NotificationPreferencesResponse>>(path = "notifications/preferences")

            check(body.success) { body.message }
            body.data?.toDomain() ?: error("Missing notification preferences")
        }

    override suspend fun updatePreferences(
        bids: Boolean?,
        messages: Boolean?,
        system: Boolean?,
    ): Unit =
        withContext(appDispatchers.io) {
            val body = patchResponse<Api<JsonElement>>(path = "notifications/preferences") {
                setBody(
                    NotificationPreferencesRequest(
                        bids = bids,
                        messages = messages,
                        system = system,
                    )
                )
            }

            check(body.success) { body.message }
        }

    private suspend inline fun <reified T> getResponse(
        path: String,
        block: HttpRequestBuilder.() -> Unit = {},
    ): T = httpClient.get(path) {
        authDataSource.addAuthorization(this)
        block()
    }.body()

    private suspend inline fun <reified T> patchResponse(
        path: String,
        block: HttpRequestBuilder.() -> Unit = {},
    ): T = httpClient.patch(path) {
        authDataSource.addAuthorization(this)
        block()
    }.body()
}
