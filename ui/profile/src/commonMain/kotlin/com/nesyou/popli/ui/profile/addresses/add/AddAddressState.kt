package com.nesyou.popli.ui.profile.addresses.add

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import com.slack.circuit.runtime.CircuitUiEvent
import com.slack.circuit.runtime.CircuitUiState

@Stable
data class AddAddressState(
    val fullName: TextFieldState,
    val phone: TextFieldState,
    val address: TextFieldState,
    val city: TextFieldState,
    val postalCode: TextFieldState,
    val label: AddressLabel,
    val isDefault: Boolean,
    val country: AddressCountry,
    val eventSink: (AddAddressEvent) -> Unit,
) : CircuitUiState

enum class AddressCountry { Morocco, France, Spain }

enum class AddressLabel { Home, Work, Family, Friends, Vacation, Other }

@Immutable
sealed interface AddAddressEvent : CircuitUiEvent {
    data object Back : AddAddressEvent
    data object OpenMap : AddAddressEvent
    data object Save : AddAddressEvent
    data class LabelChanged(val label: AddressLabel) : AddAddressEvent
    data class CountryChanged(val country: AddressCountry) : AddAddressEvent
    data class DefaultChanged(val value: Boolean) : AddAddressEvent
}
