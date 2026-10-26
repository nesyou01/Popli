package com.nesyou.popli.data.auction.mappers

import com.nesyou.popli.data.auction.responses.AuctionBidResponse
import com.nesyou.popli.data.auction.responses.AuctionDetailsResponse
import com.nesyou.popli.data.auction.responses.AuctionImageResponse
import com.nesyou.popli.data.auction.responses.AuctionSellerResponse
import com.nesyou.popli.data.auction.responses.ProductQuestionResponse
import com.nesyou.popli.data.auction.responses.ProductReplyResponse
import com.nesyou.popli.data.user.responses.PublicUserResponse
import com.nesyou.popli.domain.auction.models.AuctionBid
import com.nesyou.popli.domain.auction.models.AuctionDetails
import com.nesyou.popli.domain.auction.models.AuctionImage
import com.nesyou.popli.domain.auction.models.AuctionSeller
import com.nesyou.popli.domain.auction.models.ItemDetail
import com.nesyou.popli.domain.auction.models.ProductQuestion
import com.nesyou.popli.domain.auction.models.ProductReply
import com.nesyou.popli.domain.home.models.ProductCondition
import com.nesyou.popli.domain.models.ImmutableList
import com.nesyou.popli.domain.user.models.PublicUser

internal fun AuctionDetailsResponse.toDomain(): AuctionDetails = AuctionDetails(
    id = id,
    productId = productId,
    categoryId = categoryId,
    title = title,
    description = description,
    condition = ProductCondition.entries.first { it.value == condition },
    imageUrl = imageUrl,
    images = ImmutableList(images.map { it.toDomain() }),
    currentBidMinor = currentBidMinor,
    startingPriceMinor = startingPriceMinor,
    minimumIncrementMinor = minimumIncrementMinor,
    currency = currency,
    status = status,
    startsAt = startsAt,
    endsAt = endsAt,
    viewCount = viewCount,
    favoriteCount = favoriteCount,
    bidCount = bidCount,
    questionsCount = questionsCount,
    isFavorited = isFavorited,
    myBidMinor = myBidMinor,
    bidStatus = bidStatus,
    seller = seller.toDomain(),
    biddingActivity = ImmutableList(biddingActivity.map { it.toDomain() }),
    attributes = attributes.toMap(),
    itemDetails = ImmutableList(itemDetails.map { detail ->
        ItemDetail(key = detail.key, label = detail.label, value = detail.value)
    }),
)

internal fun AuctionImageResponse.toDomain(): AuctionImage = AuctionImage(
    id = id,
    url = url,
    sortOrder = sortOrder,
)

internal fun AuctionSellerResponse.toDomain(): AuctionSeller = AuctionSeller(
    id = id,
    name = name,
    username = username,
    avatarUrl = avatarUrl,
    isVerified = isVerified,
    rating = rating,
    reviewCount = reviewCount,
    createdAt = createdAt,
)

internal fun AuctionBidResponse.toDomain(): AuctionBid = AuctionBid(
    id = id,
    amountMinor = amountMinor,
    createdAt = createdAt,
    bidder = bidder.toDomain(),
)

internal fun ProductQuestionResponse.toDomain(): ProductQuestion = ProductQuestion(
    id = id,
    productId = productId,
    repliesCount = repliesCount,
    body = body,
    createdAt = createdAt,
    user = user.toDomain(),
    isSeller = isSeller,
    canDelete = canDelete,
)

internal fun ProductReplyResponse.toDomain(): ProductReply = ProductReply(
    id = id,
    questionId = questionId,
    body = body,
    createdAt = createdAt,
    user = user.toDomain(),
    isSeller = isSeller,
    canDelete = canDelete,
)

internal fun PublicUserResponse.toDomain(): PublicUser = PublicUser(
    id = id,
    name = name,
    username = username,
    avatarUrl = avatarUrl,
)
