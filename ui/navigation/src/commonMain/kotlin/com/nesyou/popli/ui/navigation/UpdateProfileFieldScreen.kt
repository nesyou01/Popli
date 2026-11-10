package com.nesyou.popli.ui.navigation

import com.slack.circuit.runtime.screen.PopResult
import kotlinx.serialization.Serializable

enum class ProfileField {
    Name,
    Username,
    Phone,

    About,

    Password
}

@Serializable
data class UpdateProfileFieldScreen(
    val field: ProfileField,
    val value: String,
) : AppScreen

@Serializable
data class ProfileFieldResult(val field: ProfileField, val value: String) : PopResult

@Serializable
data object ProfileUpdatedResult : PopResult
