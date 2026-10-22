package com.nesyou.popli.domain.reels.repositories

import com.nesyou.popli.domain.models.CursorPage
import com.nesyou.popli.domain.reels.models.Reel
import com.nesyou.popli.domain.reels.models.ReelComment
import com.nesyou.popli.domain.reels.models.ReelDetails
import com.nesyou.popli.domain.reels.models.ReelFeed
import com.nesyou.popli.domain.reels.models.ReelLike
import com.nesyou.popli.domain.reels.models.ReelReportReason
import com.nesyou.popli.domain.reels.models.ReelShare

interface ReelsRepository {
    suspend fun getFeed(cursor: String? = null): ReelFeed
    suspend fun getReel(reelId: Long): ReelDetails
    suspend fun uploadReel(
        auctionId: Long,
        bytes: ByteArray,
        fileName: String,
        contentType: String,
        caption: String? = null,
        hashtags: List<String> = emptyList(),
    ): Reel
    suspend fun updateReel(
        reelId: Long,
        auctionId: Long? = null,
        caption: String? = null,
        hashtags: List<String>? = null,
    ): Reel
    suspend fun deleteReel(reelId: Long)
    suspend fun setLiked(reelId: Long, isLiked: Boolean): ReelLike
    suspend fun getComments(reelId: Long, cursor: String? = null): CursorPage<ReelComment>
    suspend fun addComment(reelId: Long, body: String): ReelComment
    suspend fun deleteComment(reelId: Long, commentId: Long)
    suspend fun reportReel(reelId: Long, reason: ReelReportReason, details: String? = null)
    suspend fun recordView(reelId: Long)
    suspend fun recordShare(reelId: Long): ReelShare
}
