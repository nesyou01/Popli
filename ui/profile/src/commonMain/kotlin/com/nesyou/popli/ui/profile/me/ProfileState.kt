package com.nesyou.popli.ui.profile.me

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import com.nesyou.popli.domain.user.models.ProfileOverview
import com.slack.circuit.runtime.CircuitUiEvent
import com.slack.circuit.runtime.CircuitUiState

@Stable
data class ProfileState(
    val data: ProfileOverview? = null,
    val isLoadingProfile: Boolean = true,
    val hasProfileError: Boolean = false,
    val eventSink: (ProfileEvent) -> Unit,
) : CircuitUiState

@Immutable
sealed interface ProfileEvent : CircuitUiEvent {
    data object EditProfile : ProfileEvent
    data object MyReviews : ProfileEvent
    data object MyOrders : ProfileEvent
    data object MyBids : ProfileEvent
    data object SavedItems : ProfileEvent
    data object ReturnsDisputes : ProfileEvent
    data object Addresses : ProfileEvent
    data object PaymentsPayouts : ProfileEvent
    data object HelpSupport : ProfileEvent
    data object TermsPolicies : ProfileEvent
    data object LogOut : ProfileEvent
    data object RetryProfile : ProfileEvent
}
