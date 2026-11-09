package com.nesyou.popli.domain.policies.models

data class Policy(
    val id: Long,
    val title: String,
    val slug: String,
    val description: String,
    val icon: String,
    val iconUrl: String,
    val effectiveAt: String?,
)
