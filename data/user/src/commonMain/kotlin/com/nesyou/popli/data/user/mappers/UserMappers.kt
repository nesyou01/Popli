package com.nesyou.popli.data.user.mappers

import com.nesyou.popli.data.user.responses.ProfileListingResponse
import com.nesyou.popli.data.user.responses.ProfileOverviewResponse
import com.nesyou.popli.data.user.responses.ProfileResponse
import com.nesyou.popli.data.user.responses.PublicUserResponse
import com.nesyou.popli.data.user.responses.ReviewResponse
import com.nesyou.popli.data.user.responses.UserResponse
import com.nesyou.popli.domain.user.models.Profile
import com.nesyou.popli.domain.user.models.ProfileListing
import com.nesyou.popli.domain.user.models.ProfileOverview
import com.nesyou.popli.domain.user.models.PublicUser
import com.nesyou.popli.domain.user.models.Review
import com.nesyou.popli.domain.user.models.User

internal fun UserResponse.toDomain(): User = User(
    id = id,
    name = name,
    username = username,
    avatarUrl = avatarUrl,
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

internal fun ProfileListingResponse.toDomain(): ProfileListing = ProfileListing(
    id = id,
    productId = productId,
    title = title,
    imageUrl = imageUrl,
    currentBidMinor = currentBidMinor,
    currency = currency,
    status = status,
    startsAt = startsAt,
    endsAt = endsAt,
    viewCount = viewCount,
    favoriteCount = favoriteCount,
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

internal fun ProfileResponse.toDomain(): Profile = Profile(
    user = User(
        id = id,
        name = name,
        username = username,
        avatarUrl = avatarUrl,
        email = email,
        emailVerifiedAt = emailVerifiedAt,
        createdAt = createdAt,
        updatedAt = updatedAt,
    ),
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
    user = user.toDomain(),
    unreadNotificationCount = unreadNotificationCount,
    cartItemCount = cartItemCount,
)

internal fun ProfileResponse.toUserResponse(): UserResponse = UserResponse(
    id = id,
    name = name,
    username = username,
    avatarUrl = avatarUrl,
    email = email,
    emailVerifiedAt = emailVerifiedAt,
    createdAt = createdAt,
    updatedAt = updatedAt,
)
