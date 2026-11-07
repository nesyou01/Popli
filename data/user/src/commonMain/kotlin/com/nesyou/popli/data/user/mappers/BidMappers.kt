package com.nesyou.popli.data.user.mappers

import com.nesyou.popli.data.user.responses.BidsResponse
import com.nesyou.popli.domain.models.ImmutableList
import com.nesyou.popli.domain.models.Page
import com.nesyou.popli.domain.user.models.BidCounts
import com.nesyou.popli.domain.user.models.BidsPage

internal fun BidsResponse.toDomain(): BidsPage = BidsPage(
    page = Page(
        data = ImmutableList(data.map { it.toDomain() }),
        currentPage = meta.currentPage,
        lastPage = meta.lastPage,
        perPage = meta.perPage,
        total = meta.total,
    ),
    counts = BidCounts(
        all = meta.counts.all,
        active = meta.counts.active,
        ended = meta.counts.ended,
    ),
)
