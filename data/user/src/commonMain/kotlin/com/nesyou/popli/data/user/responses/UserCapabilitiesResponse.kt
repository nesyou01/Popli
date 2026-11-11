package com.nesyou.popli.data.user.responses

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UserCapabilitiesResponse(
    @SerialName("can_create_listing")
    val canCreateListing: Boolean,
    @SerialName("can_moderate_reels")
    val canModerateReels: Boolean,
    @SerialName("can_manage_roles")
    val canManageRoles: Boolean,
)
