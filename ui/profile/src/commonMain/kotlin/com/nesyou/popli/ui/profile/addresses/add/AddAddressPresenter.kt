package com.nesyou.popli.ui.profile.addresses.add

import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.nesyou.popli.ui.navigation.AddAddressScreen
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.Navigator
import com.slack.circuit.runtime.presenter.Presenter
import com.slack.circuit.runtime.screen.Screen
import me.tatarka.inject.annotations.Assisted
import me.tatarka.inject.annotations.Inject

@Inject
class AddAddressPresenter(
    @Assisted private val navigator: Navigator,
) : Presenter<AddAddressState> {
    @Composable
    override fun present(): AddAddressState {
        var label by rememberSaveable { mutableStateOf(AddressLabel.Home) }
        var country by rememberSaveable { mutableStateOf(AddressCountry.Morocco) }
        var isDefault by rememberSaveable { mutableStateOf(true) }
        return AddAddressState(
            fullName = rememberTextFieldState(),
            phone = rememberTextFieldState(),
            address = rememberTextFieldState(),
            city = rememberTextFieldState(),
            postalCode = rememberTextFieldState(),
            label = label,
            country = country,
            isDefault = isDefault,
        ) { event ->
            when (event) {
                AddAddressEvent.Back -> navigator.pop()
                AddAddressEvent.OpenMap -> Unit
                AddAddressEvent.Save -> Unit
                is AddAddressEvent.CountryChanged -> country = event.country
                is AddAddressEvent.LabelChanged -> label = event.label
                is AddAddressEvent.DefaultChanged -> isDefault = event.value
            }
        }
    }
}

@Inject
class AddAddressPresenterFactory(
    private val presenter: (Navigator) -> AddAddressPresenter,
) : Presenter.Factory {
    override fun create(screen: Screen, navigator: Navigator, context: CircuitContext): Presenter<*>? =
        if (screen is AddAddressScreen) presenter(navigator) else null
}
