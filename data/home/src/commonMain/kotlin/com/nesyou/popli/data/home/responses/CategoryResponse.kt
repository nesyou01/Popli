package com.nesyou.popli.data.home.responses

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CategoryResponse(
    @SerialName("id")
    val id: Long,
    @SerialName("name")
    val name: String,
    @SerialName("slug")
    val slug: String,
    @SerialName("icon")
    val icon: String,
    @SerialName("icon_url")
    val iconUrl: String,
    val attributes: List<CategoryAttributeResponse> = emptyList(),
)

@Serializable
data class CategoryAttributeResponse(
    val key: String,
    val label: String,
    val type: String,
    val options: List<String> = emptyList(),
    @SerialName("is_required") val isRequired: Boolean = false,
    @SerialName("sort_order") val sortOrder: Int = 0,
)
