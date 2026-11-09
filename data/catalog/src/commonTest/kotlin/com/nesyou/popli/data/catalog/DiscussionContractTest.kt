package com.nesyou.popli.data.catalog

import com.nesyou.popli.data.catalog.mappers.toDomain
import com.nesyou.popli.data.catalog.responses.ProductQuestionResponse
import com.nesyou.popli.data.catalog.responses.ReplyResultResponse
import com.nesyou.popli.data.core.mappers.toDomain
import com.nesyou.popli.data.core.responses.Api
import com.nesyou.popli.data.core.responses.PageResponse
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DiscussionContractTest {
    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun mapsQuestionsWithPaginationAndDefaultReplyCount() {
        val page = json.decodeFromString<Api<PageResponse<ProductQuestionResponse>>>(
            """{"success":true,"message":"Retrieved successfully.","data":{
                "data": [{"id": 1, "product_id": 10, "body": "Available?", "created_at": null,
                    "user": {"id": 2, "name": "Buyer", "username": null, "avatar_url": null},
                    "is_seller": false, "can_delete": true}],
                "meta": {"current_page": 1, "last_page": 2, "per_page": 10, "total": 11},
                "links": {"next": "http://localhost/api/v1/products/10/questions?page=2"}
            }}"""
        ).data!!.toDomain(ProductQuestionResponse::toDomain)
        assertTrue(page.hasNextPage)
        assertEquals(11L, page.total)
        val question = page.data.single()
        assertEquals(10L, question.productId)
        assertEquals(0L, question.repliesCount)
        assertEquals("Buyer", question.user.name)
        assertNull(question.createdAt)
        assertFalse(question.isSeller)
        assertTrue(question.canDelete)
    }

    @Test
    fun mapsSellerReplyFromApiEnvelope() {
        val reply = json.decodeFromString<Api<ReplyResultResponse>>(
            """{
                "success": true, "message": "Reply added successfully.", "data": {"reply": {
                    "id": 3, "question_id": 1, "body": "Yes", "created_at": "2026-10-31T10:00:00Z",
                    "user": {"id": 4, "name": "Seller", "username": "seller", "avatar_url": null},
                    "is_seller": true, "can_delete": false
                }}
            }"""
        ).data!!.reply.toDomain()
        assertEquals(1L, reply.questionId)
        assertEquals("Yes", reply.body)
        assertTrue(reply.isSeller)
        assertFalse(reply.canDelete)
        assertEquals("2026-10-31T10:00:00Z", reply.createdAt)
    }
}
