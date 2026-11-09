package com.nesyou.popli.domain.policies.models

data class PolicyDetails(
    val policy: Policy,
    val body: String,
    val bodyFormat: String,
    val updatedAt: String?,
)
