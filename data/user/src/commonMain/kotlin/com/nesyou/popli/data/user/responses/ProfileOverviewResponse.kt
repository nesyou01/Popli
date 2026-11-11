package com.nesyou.popli.data.user.responses

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ProfileOverviewResponse(
    @SerialName("user")
    val user: UserResponse,
    @SerialName("profile")
    val profile: ProfileResponse,
    @SerialName("unread_notification_count")
    val unreadNotificationCount: Long,
    @SerialName("cart_item_count")
    val cartItemCount: Long,
)
