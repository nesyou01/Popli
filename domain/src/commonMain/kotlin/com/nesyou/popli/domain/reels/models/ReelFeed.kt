package com.nesyou.popli.domain.reels.models

import com.nesyou.popli.domain.models.ImmutableList

data class ReelFeed(
    val data: ImmutableList<Reel>,
    val unreadNotificationCount: Long,
    val cartItemCount: Long,
    val serverTime: String?,
    val nextCursor: String?,
    val previousCursor: String?,
)

data class ReelDetails(
    val reel: Reel,
    val serverTime: String?,
)
data class ReelLike(
    val likeCount: Long,
    val isLiked: Boolean,
)
data class ReelShare(
    val reelId: Long,
    val shareCount: Long,
)

enum class ReelReportReason {
    Spam, Scam, Inappropriate, Counterfeit, Other
}
