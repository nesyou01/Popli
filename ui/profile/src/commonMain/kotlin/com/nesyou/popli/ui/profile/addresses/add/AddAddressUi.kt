package com.nesyou.popli.ui.profile.addresses.add

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.add_new_address
import com.nesyou.popli.resources.address
import com.nesyou.popli.resources.address_hint
import com.nesyou.popli.resources.city
import com.nesyou.popli.resources.city_hint
import com.nesyou.popli.resources.full_name
import com.nesyou.popli.resources.full_name_hint
import com.nesyou.popli.resources.ic_arrow_forward
import com.nesyou.popli.resources.ic_building
import com.nesyou.popli.resources.ic_hash
import com.nesyou.popli.resources.ic_map_pin
import com.nesyou.popli.resources.ic_phone
import com.nesyou.popli.resources.ic_profile
import com.nesyou.popli.resources.phone_number
import com.nesyou.popli.resources.phone_number_hint
import com.nesyou.popli.resources.postal_code
import com.nesyou.popli.resources.postal_code_hint
import com.nesyou.popli.resources.save_address
import com.nesyou.popli.ui.core.components.AppButton
import com.nesyou.popli.ui.core.components.AppTextField
import com.nesyou.popli.ui.core.components.BackIconButton
import com.nesyou.popli.ui.navigation.AddAddressScreen
import com.nesyou.popli.ui.profile.components.AddressCountryField
import com.nesyou.popli.ui.profile.components.AddressLabelSelector
import com.nesyou.popli.ui.profile.components.AddressMapCard
import com.nesyou.popli.ui.profile.components.DefaultAddressCard
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.screen.Screen
import com.slack.circuit.runtime.ui.Ui
import com.slack.circuit.runtime.ui.ui
import me.tatarka.inject.annotations.Inject
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Inject
class AddAddressUiFactory : Ui.Factory {
    override fun create(screen: Screen, context: CircuitContext): Ui<*>? =
        if (screen is AddAddressScreen) ui<AddAddressState> { state, modifier ->
            AddAddressUi(state = state, modifier = modifier)
        } else null
}

@Composable
internal fun AddAddressUi(state: AddAddressState, modifier: Modifier = Modifier) {
    Scaffold(
        modifier = modifier,
        topBar = {
            AddressesTopBar(
                title = stringResource(Res.string.add_new_address),
                onBack = { state.eventSink(AddAddressEvent.Back) },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).fillMaxSize().imePadding()
                .verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            AddressMapCard(onOpenMap = { state.eventSink(AddAddressEvent.OpenMap) })

            AppTextField(
                label = Res.string.full_name,
                state = state.fullName,
                hint = Res.string.full_name_hint,
                leadingIcon = { AddressFieldIcon(Res.drawable.ic_profile) },
            )

            AppTextField(
                label = Res.string.phone_number,
                state = state.phone,
                hint = Res.string.phone_number_hint,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                leadingIcon = { AddressFieldIcon(Res.drawable.ic_phone) },
            )

            AddressLabelSelector(
                selected = state.label,
                onSelect = { state.eventSink(AddAddressEvent.LabelChanged(it)) },
            )

            AppTextField(
                label = Res.string.address,
                state = state.address,
                hint = Res.string.address_hint,
                multiline = true,
                withHeight = false,
                leadingIcon = { AddressFieldIcon(Res.drawable.ic_map_pin) },
            )

            AppTextField(
                label = Res.string.city,
                state = state.city,
                hint = Res.string.city_hint,
                leadingIcon = { AddressFieldIcon(Res.drawable.ic_building) },
            )

            AppTextField(
                label = Res.string.postal_code,
                state = state.postalCode,
                hint = Res.string.postal_code_hint,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                leadingIcon = { AddressFieldIcon(Res.drawable.ic_hash) },
            )

            AddressCountryField(
                selected = state.country,
                onSelect = { state.eventSink(AddAddressEvent.CountryChanged(it)) },
            )

            DefaultAddressCard(
                checked = state.isDefault,
                onCheckedChange = { state.eventSink(AddAddressEvent.DefaultChanged(it)) },
            )

            AppButton(onClick = { state.eventSink(AddAddressEvent.Save) }) {
                Text(stringResource(Res.string.save_address))
                Spacer(Modifier.width(12.dp))
                AddressFieldIcon(Res.drawable.ic_arrow_forward)
            }
        }
    }
}

@Composable
private fun AddressFieldIcon(icon: DrawableResource) {
    Icon(
        painter = painterResource(icon),
        contentDescription = null,
        modifier = Modifier.padding(start = 5.dp).size(22.dp),
    )
}

@Composable
private fun AddressesTopBar(title: String, onBack: () -> Unit) {
    CenterAlignedTopAppBar(
        title = { Text(title) },
        navigationIcon = { BackIconButton(onClick = onBack) },
    )
}
