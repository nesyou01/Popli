package com.nesyou.popli.domain.reels.models

import com.nesyou.popli.domain.models.ImmutableList

data class Reel(
    val id: Long,
    val caption: String,
    val hashtags: ImmutableList<String>,
    val status: String,
    val videoUrl: String? = null,
    val thumbnailUrl: String? = null,
    val durationMs: Long? = null,
    val width: Long? = null,
    val height: Long? = null,
    val publishedAt: String? = null,
    val failureReason: String? = null,
    val likeCount: Long,
    val commentCount: Long,
    val viewCount: Long,
    val shareCount: Long,
    val isLiked: Boolean,
    val isOwner: Boolean,
    val seller: ReelSeller,
    val listing: ReelListing? = null,
)
