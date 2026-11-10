package com.nesyou.popli.ui.profile.edit

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import com.nesyou.popli.domain.sell.models.ListingMedia
import com.nesyou.popli.domain.user.models.User
import com.nesyou.popli.ui.navigation.ProfileField
import com.slack.circuit.runtime.CircuitUiEvent
import com.slack.circuit.runtime.CircuitUiState
import org.jetbrains.compose.resources.StringResource

@Stable
data class EditProfileState(
    val user: User?,
    val isLoading: Boolean,
    val loadError: Exception?,
    val isUploading: Boolean,
    val uploadError: String?,
    val photoError: StringResource?,
    val eventSink: (EditProfileEvent) -> Unit,
) : CircuitUiState

@Immutable
sealed interface EditProfileEvent : CircuitUiEvent {
    data object Back : EditProfileEvent
    data object Retry : EditProfileEvent
    data object PhotoReadFailed : EditProfileEvent
    data class PhotoSelected(val photo: ListingMedia) : EditProfileEvent
    data class Edit(val field: ProfileField) : EditProfileEvent
}
