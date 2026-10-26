package com.nesyou.popli.domain.auction.repositories

import com.nesyou.popli.domain.auction.models.AuctionDetails
import com.nesyou.popli.domain.auction.models.DiscussionReportReason
import com.nesyou.popli.domain.auction.models.ProductQuestion
import com.nesyou.popli.domain.auction.models.ProductReply
import com.nesyou.popli.domain.models.Page

interface AuctionRepository {
    suspend fun getAuction(auctionId: Long): AuctionDetails

    suspend fun setFavorite(auctionId: Long, isFavorite: Boolean)

    suspend fun recordView(auctionId: Long)

    suspend fun getQuestions(productId: Long, page: Int, perPage: Int): Page<ProductQuestion>

    suspend fun addQuestion(productId: Long, body: String): ProductQuestion

    suspend fun deleteQuestion(productId: Long, questionId: Long)

    suspend fun reportQuestion(
        productId: Long,
        questionId: Long,
        reason: DiscussionReportReason,
        details: String? = null,
    )

    suspend fun getReplies(productId: Long, questionId: Long, page: Int, perPage: Int): Page<ProductReply>

    suspend fun addReply(productId: Long, questionId: Long, body: String): ProductReply

    suspend fun deleteReply(productId: Long, questionId: Long, replyId: Long)

    suspend fun reportReply(
        productId: Long,
        questionId: Long,
        replyId: Long,
        reason: DiscussionReportReason,
        details: String? = null,
    )
}
