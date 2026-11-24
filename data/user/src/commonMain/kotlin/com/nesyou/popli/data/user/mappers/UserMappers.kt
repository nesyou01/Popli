package com.nesyou.popli.data.user.mappers

import com.nesyou.popli.data.catalog.responses.AuctionSummaryResponse
import com.nesyou.popli.data.core.responses.PublicUserResponse
import com.nesyou.popli.data.user.responses.ProfileResponse
import com.nesyou.popli.data.user.responses.ReviewResponse
import com.nesyou.popli.data.user.responses.ReviewUserResponse
import com.nesyou.popli.domain.user.models.Profile
import com.nesyou.popli.domain.user.models.ProfileListing
import com.nesyou.popli.domain.user.models.PublicUser
import com.nesyou.popli.domain.user.models.Review
import com.nesyou.popli.domain.user.models.ReviewUser

internal fun ProfileResponse.toDomain(): Profile = Profile(
    id = id,
    name = name.orEmpty(),
    isVerifiedSeller = isVerifiedSeller,
    isTopSeller = isTopSeller,
    notificationPreferences = notificationPreferences,
    itemsForSaleCount = itemsForSaleCount,
    soldAuctionCount = soldAuctionCount,
    reviewCount = reviewCount,
    averageRating = averageRating,
    username = username,
    avatarUrl = avatarUrl,
    phoneNumber = phoneNumber,
    bio = bio,
    email = email,
    emailVerifiedAt = emailVerifiedAt,
    createdAt = createdAt,
    updatedAt = updatedAt,
)

internal fun PublicUserResponse.toDomain(): PublicUser = PublicUser(
    id = id,
    name = name,
    username = username,
    avatarUrl = avatarUrl,
)

internal fun AuctionSummaryResponse.toDomain(): ProfileListing = ProfileListing(
    id = id,
    productId = requireNotNull(productId),
    title = title,
    imageUrl = imageUrl,
    currentBidMinor = currentBidMinor,
    currency = currency,
    status = requireNotNull(status),
    startsAt = startsAt,
    endsAt = endsAt,
    viewCount = requireNotNull(viewCount),
    favoriteCount = requireNotNull(favoriteCount),
    bidCount = bidCount,
    isFavorited = isFavorited,
    myBidMinor = myBidMinor,
    bidStatus = bidStatus,
    seller = seller.toDomain(),
)

internal fun ReviewUserResponse.toDomain(): ReviewUser = ReviewUser(
    id = id,
    name = name,
    username = username,
    avatarUrl = avatarUrl,
)

internal fun ReviewResponse.toDomain(): Review = Review(
    id = id,
    rating = rating,
    comment = comment,
    createdAt = createdAt,
    updatedAt = updatedAt,
    reviewer = reviewer.toDomain(),
)
