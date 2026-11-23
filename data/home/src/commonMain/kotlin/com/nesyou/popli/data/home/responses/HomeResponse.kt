package com.nesyou.popli.data.home.responses

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class HomeResponse(
    val banners: List<BannerResponse>,
    @SerialName("popularAuctions")
    val popularAuctions: List<HomeFeedCardResponse>,
    @SerialName("endingSoon")
    val endingSoon: List<HomeFeedCardResponse>,
    @SerialName("serverTime")
    val serverTime: String,
)
