package com.nesyou.popli.data.notifications

import com.nesyou.popli.data.core.mappers.toDomain
import com.nesyou.popli.data.core.responses.Api
import com.nesyou.popli.data.core.responses.PageResponse
import com.nesyou.popli.data.notifications.mappers.toDomain
import com.nesyou.popli.data.notifications.requests.NotificationPreferencesRequest
import com.nesyou.popli.data.notifications.responses.MarkAllReadResponse
import com.nesyou.popli.data.notifications.responses.NotificationResponse
import com.nesyou.popli.domain.notifications.models.NotificationCategory
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class NotificationContractTest {
    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun mapsPaginatedNotifications() {
        val response = json.decodeFromString<Api<PageResponse<NotificationResponse>>>(
            """{"success":true,"message":"Retrieved successfully.","data":{
                "data": [{
                    "id": "7d5b2c1e-f1ba-4e20-a3cd-3d275c24211a",
                    "type": "new_bid", "category": "bids", "title": "New bid on your item",
                    "body": "A bid of 540 MAD", "image_url": "https://example.com/shoe.jpg",
                    "target": {"type": "auction", "id": "42"},
                    "data": {"amount": 540}, "is_read": false, "read_at": null,
                    "created_at": "2026-10-27T10:00:00Z"
                }],
                "links": {"next": "http://localhost/api/v1/notifications?page=2"},
                "meta": {"current_page": 1, "last_page": 2, "per_page": 20, "total": 21,
                    "unread_counts": {"all": 12, "bids": 4, "messages": 3, "system": 5}}
            }}"""
        ).data!!.toDomain(NotificationResponse::toDomain)
        assertEquals(21L, response.total)
        assertTrue(response.hasNextPage)
        val notification = response.data.single()
        assertEquals("7d5b2c1e-f1ba-4e20-a3cd-3d275c24211a", notification.id)
        assertEquals(NotificationCategory.Bids, notification.category)
        assertEquals("42", notification.target?.id)
        assertEquals("auction", notification.target?.type)
        assertFalse(notification.isRead)
        assertNull(notification.readAt)
    }

    @Test
    fun acceptsEmptyPageAndNullableNotificationFields() {
        val response = json.decodeFromString<Api<PageResponse<NotificationResponse>>>(
            """{"success":true,"message":"Retrieved successfully.","data":{"data": [], "meta": {"current_page": 1, "last_page": 1, "per_page": 20,
                "total": 0, "unread_counts": {"all": 0, "bids": 0, "messages": 0, "system": 0}}}}"""
        ).data!!.toDomain(NotificationResponse::toDomain)
        assertTrue(response.data.isEmpty())
        assertFalse(response.hasNextPage)
        val notification = json.decodeFromString<com.nesyou.popli.data.notifications.responses.NotificationResponse>(
            """{"id": "id", "type": "recommendation", "category": "system", "title": "Recommended",
                "body": null, "image_url": null, "target": null, "is_read": true,
                "read_at": "2026-10-27T12:00:00Z", "created_at": "2026-10-27T10:00:00Z"}"""
        ).toDomain()
        assertNull(notification.body)
        assertNull(notification.imageUrl)
        assertNull(notification.target)
        assertTrue(notification.isRead)
    }

    @Test
    fun partialPreferenceUpdatePreservesExplicitFalseAndOmitsUnchangedFields() {
        val encoded = json.encodeToString(NotificationPreferencesRequest(bids = false))
        val body = json.parseToJsonElement(encoded).jsonObject
        assertEquals(setOf("bids"), body.keys)
        assertEquals("false", body.getValue("bids").jsonPrimitive.content)
        assertEquals("{}", json.encodeToString(NotificationPreferencesRequest()))
    }

    @Test
    fun decodesMutationResponseShapes() {
        val readAll = json.decodeFromString<Api<MarkAllReadResponse>>(
            """{"success": true, "message": "All notifications marked as read.", "data": {"updated_count": 3}}"""
        )
        assertEquals(3L, readAll.data?.updatedCount)
        val read = json.decodeFromString<Api<JsonElement>>(
            """{"success": true, "message": "Notification marked as read.", "data": null}"""
        )
        assertTrue(read.success)
        val preferences = json.decodeFromString<Api<JsonElement>>(
            """{"success": true, "message": "Notification preferences updated.", "data": []}"""
        )
        assertTrue(preferences.success)
    }
}
