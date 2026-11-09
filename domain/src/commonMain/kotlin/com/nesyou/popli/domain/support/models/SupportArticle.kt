package com.nesyou.popli.domain.support.models

data class SupportArticle(
    val id: Long,
    val title: String,
    val slug: String,
    val summary: String,
    val body: String,
    val bodyFormat: String,
    val topic: SupportTopic,
)
