package com.nesyou.popli.domain.user.models

import com.nesyou.popli.domain.models.Page

data class BidsPage(
    val page: Page<MyBid>,
    val counts: BidCounts,
)
