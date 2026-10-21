package com.nesyou.popli.domain.home.models

data class Seller(
    val id: Long,
    val username: String,
    val avatarUrl: String,
    val itemCount: Long? = null,
)
