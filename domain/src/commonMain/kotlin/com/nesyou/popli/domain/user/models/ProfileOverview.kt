package com.nesyou.popli.domain.user.models

data class ProfileOverview(
    val user: Profile,
    val unreadNotificationCount: Long,
    val cartItemCount: Long,
)
