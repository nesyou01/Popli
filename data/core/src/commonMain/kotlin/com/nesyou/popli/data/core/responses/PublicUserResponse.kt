package com.nesyou.popli.data.core.responses

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PublicUserResponse(
    @SerialName("id")
    val id: Long,
    @SerialName("name")
    val name: String = "",
    @SerialName("username")
    val username: String? = null,
    @SerialName("avatar_url")
    val avatarUrl: String? = null,
    @SerialName("item_count")
    val itemCount: Long? = null,
)
