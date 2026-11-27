package com.nesyou.popli.data.user.mappers

import com.nesyou.popli.data.user.responses.BidsResponse
import com.nesyou.popli.data.user.responses.MyBidResponse
import com.nesyou.popli.domain.models.ImmutableList
import com.nesyou.popli.domain.models.Page
import com.nesyou.popli.domain.user.models.BidCounts
import com.nesyou.popli.domain.user.models.BidsPage
import com.nesyou.popli.domain.user.models.MyBid

internal fun BidsResponse.toDomain(): BidsPage {
    return BidsPage(
        page = Page(
            data = ImmutableList(data.map { it.toDomain() }),
            currentPage = meta.page,
            lastPage = ((meta.total + meta.perPage - 1) / meta.perPage)
                .coerceAtMost(Int.MAX_VALUE.toLong()).toInt(),
            perPage = meta.perPage,
            total = meta.total,
        ),
        counts = BidCounts(
            all = meta.counts.all,
            active = meta.counts.active,
            ended = meta.counts.ended,
        ),
    )
}

internal fun MyBidResponse.toDomain(): MyBid = MyBid(
    auctionId = auctionId,
    productId = productId,
    title = title,
    imageUrl = imageUrl,
    auctionStatus = auctionStatus,
    bidStatus = bidStatus,
    currentBidMinor = currentBidMinor,
    myBidMinor = myBidMinor,
    bidCount = bidCount,
    currency = currency,
    startsAt = startsAt,
    endsAt = endsAt,
    isFavorited = isFavorited,
    seller = seller.toDomain(),
)
