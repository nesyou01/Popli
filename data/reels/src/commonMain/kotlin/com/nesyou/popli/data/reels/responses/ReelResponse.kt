package com.nesyou.popli.data.reels.responses

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ReelResponse(
    @SerialName("id")
    val id: Long,
    @SerialName("caption")
    val caption: String,
    @SerialName("hashtags")
    val hashtags: List<String>,
    @SerialName("status")
    val status: String,
    @SerialName("video_url")
    val videoUrl: String? = null,
    @SerialName("thumbnail_url")
    val thumbnailUrl: String? = null,
    @SerialName("duration_ms")
    val durationMs: Long? = null,
    @SerialName("width")
    val width: Long? = null,
    @SerialName("height")
    val height: Long? = null,
    @SerialName("published_at")
    val publishedAt: String? = null,
    @SerialName("failure_reason")
    val failureReason: String? = null,
    @SerialName("like_count")
    val likeCount: Long,
    @SerialName("comment_count")
    val commentCount: Long,
    @SerialName("view_count")
    val viewCount: Long,
    @SerialName("share_count")
    val shareCount: Long,
    @SerialName("is_liked")
    val isLiked: Boolean,
    @SerialName("is_owner")
    val isOwner: Boolean,
    @SerialName("seller")
    val seller: ReelSellerResponse,
    @SerialName("listing")
    val listing: ReelListingResponse? = null,
)
