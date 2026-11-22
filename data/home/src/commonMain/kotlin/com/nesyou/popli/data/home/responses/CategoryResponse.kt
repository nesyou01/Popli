package com.nesyou.popli.data.home.responses

import kotlinx.serialization.Serializable

@Serializable
internal data class CategoryResponse(
    val id: String,
    val name: String,
    val slug: String,
    val iconUrl: String,
)
