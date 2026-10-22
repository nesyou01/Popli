package com.nesyou.popli.data.reels.responses

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class ReelResultResponse(
    val reel: ReelResponse,
    @SerialName("server_time") val serverTime: String? = null,
)
@Serializable
internal data class ReelCommentResultResponse(
    val comment: ReelCommentResponse,
)
@Serializable
internal data class ReelLikeResponse(
    @SerialName("like_count") val likeCount: Long,
    @SerialName("is_liked") val isLiked: Boolean,
)
@Serializable
internal data class ReelShareResponse(
    @SerialName("reel_id") val reelId: Long,
    @SerialName("share_count") val shareCount: Long,
)
@Serializable
internal data class ReelFeedResponse(
    val data: List<ReelResponse>,
    val meta: ReelFeedMetaResponse,
)
@Serializable
internal data class ReelFeedMetaResponse(
    @SerialName("unread_notification_count") val unreadNotificationCount: Long,
    @SerialName("cart_item_count") val cartItemCount: Long,
    @SerialName("server_time") val serverTime: String?,
    @SerialName("next_cursor") val nextCursor: String? = null,
    @SerialName("prev_cursor") val previousCursor: String? = null,
)
@Serializable
internal data class ReelCommentsResponse(
    val data: List<ReelCommentResponse>,
    val meta: ReelCommentsMetaResponse,
)
@Serializable
internal data class ReelCommentsMetaResponse(
    @SerialName("next_cursor") val nextCursor: String?,
    @SerialName("prev_cursor") val previousCursor: String?,
)
