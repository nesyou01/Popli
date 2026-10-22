package com.nesyou.popli.data.reels.mappers

import com.nesyou.popli.data.reels.responses.ReelCommentResponse
import com.nesyou.popli.data.reels.responses.ReelCommentUserResponse
import com.nesyou.popli.data.reels.responses.ReelListingResponse
import com.nesyou.popli.data.reels.responses.ReelResponse
import com.nesyou.popli.data.reels.responses.ReelSellerResponse
import com.nesyou.popli.domain.models.ImmutableList
import com.nesyou.popli.domain.reels.models.Reel
import com.nesyou.popli.domain.reels.models.ReelComment
import com.nesyou.popli.domain.reels.models.ReelListing
import com.nesyou.popli.domain.reels.models.ReelSeller
import com.nesyou.popli.domain.user.models.PublicUser

internal fun ReelResponse.toDomain(): Reel = Reel(
    id = id,
    caption = caption,
    hashtags = ImmutableList(hashtags),
    status = status,
    videoUrl = videoUrl,
    thumbnailUrl = thumbnailUrl,
    durationMs = durationMs,
    width = width,
    height = height,
    publishedAt = publishedAt,
    failureReason = failureReason,
    likeCount = likeCount,
    commentCount = commentCount,
    viewCount = viewCount,
    shareCount = shareCount,
    isLiked = isLiked,
    isOwner = isOwner,
    seller = seller.toDomain(),
    listing = listing?.toDomain(),
)

internal fun ReelListingResponse.toDomain(): ReelListing = ReelListing(
    id = id,
    productId = productId,
    title = title,
    imageUrl = imageUrl,
    currentBidMinor = currentBidMinor,
    currency = currency,
    status = status,
    startsAt = startsAt,
    endsAt = endsAt,
    isAvailable = isAvailable,
)

internal fun ReelCommentResponse.toDomain(): ReelComment = ReelComment(
    id = id,
    body = body,
    createdAt = createdAt,
    user = user.toDomain(),
    canDelete = canDelete,
)

internal fun ReelSellerResponse.toDomain(): ReelSeller = ReelSeller(
    id = id,
    name = name,
    username = username,
    avatarUrl = avatarUrl,
    isVerified = isVerified,
    isFollowed = isFollowed,
)

internal fun ReelCommentUserResponse.toDomain(): PublicUser = PublicUser(
    id = id,
    name = name,
    username = username,
    avatarUrl = avatarUrl,
)

