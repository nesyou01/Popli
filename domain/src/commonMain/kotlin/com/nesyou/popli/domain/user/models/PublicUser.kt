package com.nesyou.popli.domain.user.models

data class PublicUser(
    val id: Long,
    val name: String = "",
    val username: String? = null,
    val avatarUrl: String? = null,
)
