package com.nesyou.popli.domain.banners.models

data class Banner(
    val id: Long,
    val title: String,
    val imageUrl: String,
    val destinationUrl: String?,
)
