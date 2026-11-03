package com.nesyou.popli.domain.home.models

data class Category(
    val id: Long,
    val name: String,
    val slug: String,
    val icon: String,
    val iconUrl: String,
    val attributes: List<CategoryAttribute> = emptyList(),
)

data class CategoryAttribute(
    val key: String,
    val label: String,
    val type: String,
    val options: List<String> = emptyList(),
    val isRequired: Boolean = false,
)
