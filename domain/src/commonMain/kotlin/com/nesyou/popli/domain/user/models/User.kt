package com.nesyou.popli.domain.user.models

data class User(
    val id: Long,
    val name: String = "",
    val username: String? = null,
    val avatarUrl: String? = null,
    val email: String = "",
    val emailVerifiedAt: String? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null,
    val phoneNumber: String? = null,
    val bio: String? = null,
)
