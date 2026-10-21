package com.nesyou.popli.domain.home.models

import com.nesyou.popli.domain.models.ImmutableList

data class Home(
    val categories: ImmutableList<Category>,
    val liveNow: ImmutableList<LiveShowCard>,
    val auctionsForYou: ImmutableList<Auction>,
    val endingSoon: ImmutableList<Auction>,
    val recommendedLiveShows: ImmutableList<LiveShowCard>,
)
