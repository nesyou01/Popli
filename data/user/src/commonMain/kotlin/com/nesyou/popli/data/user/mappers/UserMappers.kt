package com.nesyou.popli.data.user.mappers

import com.nesyou.popli.data.catalog.responses.AuctionSummaryResponse
import com.nesyou.popli.data.core.responses.PublicUserResponse
import com.nesyou.popli.data.user.responses.ProfileOverviewResponse
import com.nesyou.popli.data.user.responses.ProfileResponse
import com.nesyou.popli.data.user.responses.ReviewResponse
import com.nesyou.popli.data.user.responses.UserResponse
import com.nesyou.popli.domain.user.models.Profile
import com.nesyou.popli.domain.user.models.ProfileListing
import com.nesyou.popli.domain.user.models.ProfileOverview
import com.nesyou.popli.domain.user.models.PublicUser
import com.nesyou.popli.domain.user.models.Review
import com.nesyou.popli.domain.user.models.User

internal fun UserResponse.toDomain(profile: ProfileResponse): User = User(
    id = id,
    name = profile.name,
    username = profile.username,
    avatarUrl = profile.avatarUrl,
    phoneNumber = phoneNumber,
    bio = profile.bio,
    email = email.orEmpty(),
    emailVerifiedAt = emailVerifiedAt,
    createdAt = profile.createdAt,
    updatedAt = profile.updatedAt,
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

internal fun ProfileResponse.toDomain(account: UserResponse): Profile = Profile(
    user = account.toDomain(profile = this),
    isVerified = isVerified,
    isTopSeller = isTopSeller,
    rating = rating,
    reviewCount = reviewCount,
    itemsForSaleCount = itemsForSaleCount,
    itemsSoldCount = itemsSoldCount,
    followersCount = followersCount,
    followingCount = followingCount,
)

internal fun ProfileOverviewResponse.toDomain(): ProfileOverview = ProfileOverview(
    user = profile.toDomain(account = user),
    unreadNotificationCount = unreadNotificationCount,
    cartItemCount = cartItemCount,
)
