package com.nesyou.popli.data.home.responses

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class BannerResponse(
    val id: Long,
    val title: String,
    @SerialName("image_url")
    val imageUrl: String,
    @SerialName("destination_url")
    val destinationUrl: String? = null,
)
