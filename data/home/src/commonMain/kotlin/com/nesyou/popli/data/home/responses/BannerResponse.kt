package com.nesyou.popli.data.home.responses

import kotlinx.serialization.Serializable

@Serializable
data class BannerResponse(
    val id: String,
    val title: String,
    val imageUrl: String,
    val destinationUrl: String?,
)
