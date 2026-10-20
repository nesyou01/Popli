package com.nesyou.popli.domain.home.models

data class Home(
    val categories: List<Category>,
    val liveNow: List<LiveShowCard>,
    val auctionsForYou: List<AuctionCard>,
    val endingSoon: List<AuctionCard>,
    val recommendedLiveShows: List<LiveShowCard>,
)
