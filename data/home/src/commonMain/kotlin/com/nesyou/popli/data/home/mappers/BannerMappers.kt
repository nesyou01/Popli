package com.nesyou.popli.data.home.mappers

import com.nesyou.popli.data.home.responses.BannerResponse
import com.nesyou.popli.domain.banners.models.Banner

fun BannerResponse.toDomain(): Banner = Banner(
    id = id,
    title = title,
    imageUrl = imageUrl,
    destinationUrl = destinationUrl,
)
