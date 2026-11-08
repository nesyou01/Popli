package com.nesyou.popli.domain.home.models

import com.nesyou.popli.domain.banners.models.Banner
import com.nesyou.popli.domain.models.ImmutableList

data class Home(
    val auctionsForYou: ImmutableList<Auction>,
    val endingSoon: ImmutableList<Auction>,
    val banners: ImmutableList<Banner> = ImmutableList(),
)
