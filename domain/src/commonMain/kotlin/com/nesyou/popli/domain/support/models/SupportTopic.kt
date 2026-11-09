package com.nesyou.popli.domain.support.models

data class SupportTopic(
    val id: Long,
    val title: String,
    val slug: String,
    val description: String,
    val icon: String,
    val iconUrl: String,
)
