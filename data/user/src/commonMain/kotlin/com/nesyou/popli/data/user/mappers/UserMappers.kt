package com.nesyou.popli.data.user.mappers

import com.nesyou.popli.data.catalog.responses.AuctionSummaryResponse
import com.nesyou.popli.data.core.responses.PublicUserResponse
import com.nesyou.popli.data.user.responses.ProfileOverviewResponse
import com.nesyou.popli.data.user.responses.ProfileResponse
import com.nesyou.popli.data.user.responses.ReviewResponse
import com.nesyou.popli.domain.user.models.Profile
import com.nesyou.popli.domain.user.models.ProfileListing
import com.nesyou.popli.domain.user.models.ProfileOverview
import com.nesyou.popli.domain.user.models.PublicUser
import com.nesyou.popli.domain.user.models.Review
import com.nesyou.popli.domain.user.models.User

internal fun ProfileResponse.toDomainUser(accountId: Long): User = User(
    id = accountId,
    name = name.orEmpty(),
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

internal fun ReviewResponse.toDomain(): Review = Review(
    id = id,
    rating = rating,
    comment = comment,
    createdAt = createdAt,
    reviewer = reviewer.toDomain(),
)

private fun ProfileResponse.toDomain(accountId: Long): Profile = Profile(
    user = toDomainUser(accountId),
    isVerified = sellerVerifiedAt != null,
    isTopSeller = topSellerAt != null,
    rating = null,
    reviewCount = 0,
    itemsForSaleCount = 0,
    itemsSoldCount = 0,
    followersCount = 0,
    followingCount = 0,
)

internal fun ProfileOverviewResponse.toDomain(): ProfileOverview = ProfileOverview(
    user = profile.toDomain(accountId = user.id),
    unreadNotificationCount = unreadNotificationCount,
    cartItemCount = cartItemCount,
)
