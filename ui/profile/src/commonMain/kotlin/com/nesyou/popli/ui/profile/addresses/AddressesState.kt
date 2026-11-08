package com.nesyou.popli.ui.profile.addresses

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import com.slack.circuit.runtime.CircuitUiEvent
import com.slack.circuit.runtime.CircuitUiState
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource

@Stable
data class AddressesState(
    val addresses: List<AddressSummary> = emptyList(),
    val eventSink: (AddressesEvent) -> Unit,
) : CircuitUiState


@Immutable
data class AddressSummary(
    val id: String,
    val label: StringResource,
    val address: String,
    val icon: DrawableResource,
    val isDefault: Boolean = false,
)

@Immutable
sealed interface AddressesEvent : CircuitUiEvent {
    data object Back : AddressesEvent
    data object Add : AddressesEvent
    data class More(val addressId: String) : AddressesEvent
}
