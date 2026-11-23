package com.nesyou.popli.domain.home.models

import com.nesyou.popli.domain.models.ImmutableList

data class Home(
    val popularAuctions: ImmutableList<HomeFeedItem>,
    val endingSoon: ImmutableList<HomeFeedItem>,
    val serverTime: String,
)
