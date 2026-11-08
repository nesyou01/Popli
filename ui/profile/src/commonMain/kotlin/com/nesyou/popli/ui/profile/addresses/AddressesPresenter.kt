package com.nesyou.popli.ui.profile.addresses

import androidx.compose.runtime.Composable
import com.nesyou.popli.ui.navigation.AddAddressScreen
import com.nesyou.popli.ui.navigation.AddressesScreen
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.Navigator
import com.slack.circuit.runtime.presenter.Presenter
import com.slack.circuit.runtime.screen.Screen
import me.tatarka.inject.annotations.Assisted
import me.tatarka.inject.annotations.Inject

@Inject
class AddressesPresenter(
    @Assisted private val navigator: Navigator,
) : Presenter<AddressesState> {
    @Composable
    override fun present(): AddressesState = AddressesState { event ->
        when (event) {
            AddressesEvent.Back -> navigator.pop()
            AddressesEvent.Add -> navigator.goTo(AddAddressScreen)
            is AddressesEvent.More -> Unit
        }
    }
}

@Inject
class AddressesPresenterFactory(
    private val presenter: (Navigator) -> AddressesPresenter,
) : Presenter.Factory {
    override fun create(screen: Screen, navigator: Navigator, context: CircuitContext): Presenter<*>? =
        if (screen is AddressesScreen) presenter(navigator) else null
}
