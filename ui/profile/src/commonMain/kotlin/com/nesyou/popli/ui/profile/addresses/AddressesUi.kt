package com.nesyou.popli.ui.profile.addresses

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.add_new_address
import com.nesyou.popli.resources.addresses
import com.nesyou.popli.resources.addresses_empty
import com.nesyou.popli.resources.addresses_empty_description
import com.nesyou.popli.resources.empty_addresses_illustration
import com.nesyou.popli.resources.ic_add
import com.nesyou.popli.ui.common.components.EmptyState
import com.nesyou.popli.ui.core.components.AppButton
import com.nesyou.popli.ui.core.components.BackIconButton
import com.nesyou.popli.ui.navigation.AddressesScreen
import com.nesyou.popli.ui.profile.components.AddressCard
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.screen.Screen
import com.slack.circuit.runtime.ui.Ui
import com.slack.circuit.runtime.ui.ui
import me.tatarka.inject.annotations.Inject
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Inject
class AddressesUiFactory : Ui.Factory {
    override fun create(screen: Screen, context: CircuitContext): Ui<*>? =
        if (screen is AddressesScreen) ui<AddressesState> { state, modifier ->
            AddressesUi(state = state, modifier = modifier)
        } else null
}

@Composable
internal fun AddressesUi(state: AddressesState, modifier: Modifier = Modifier) {
    Scaffold(
        modifier = modifier,
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(stringResource(Res.string.addresses)) },
                navigationIcon = { BackIconButton(onClick = { state.eventSink(AddressesEvent.Back) }) },
            )
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(16.dp)
            ) {
                AppButton(onClick = { state.eventSink(AddressesEvent.Add) }) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_add),
                        contentDescription = null,
                        modifier = Modifier.size(24.dp),
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(stringResource(Res.string.add_new_address))
                }
            }
        },
    ) { padding ->
        if (state.addresses.isEmpty()) {
            EmptyState(
                modifier = Modifier.padding(padding).fillMaxSize(),
                title = stringResource(Res.string.addresses_empty),
                description = stringResource(Res.string.addresses_empty_description),
                illustration = Res.drawable.empty_addresses_illustration,
            )
        } else {
            LazyColumn(
                modifier = Modifier.padding(padding).fillMaxSize().padding(horizontal = 16.dp),
                contentPadding = PaddingValues(vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                items(items = state.addresses, key = { it.id }) { address ->
                    AddressCard(
                        title = stringResource(address.label),
                        address = address.address,
                        icon = address.icon,
                        isDefault = address.isDefault,
                        onMoreClick = {
                            state.eventSink(AddressesEvent.More(addressId = address.id))
                        },
                    )
                }
            }
        }
    }
}
