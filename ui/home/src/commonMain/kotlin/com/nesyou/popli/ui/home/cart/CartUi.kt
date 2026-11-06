package com.nesyou.popli.ui.home.cart

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.cart
import com.nesyou.popli.ui.core.components.BackIconButton
import com.nesyou.popli.ui.home.components.CartItemCard
import com.nesyou.popli.ui.home.components.CartSummary
import com.nesyou.popli.ui.navigation.CartScreen
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.screen.Screen
import com.slack.circuit.runtime.ui.Ui
import com.slack.circuit.runtime.ui.ui
import me.tatarka.inject.annotations.Inject
import org.jetbrains.compose.resources.stringResource

@Inject
class CartUiFactory : Ui.Factory {
    override fun create(screen: Screen, context: CircuitContext): Ui<*>? = when (screen) {
        is CartScreen -> ui<CartState> { state, modifier ->
            CartUi(state = state, modifier = modifier)
        }

        else -> null
    }
}

@Composable
fun CartUi(
    state: CartState,
    modifier: Modifier = Modifier,
) {

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            CartTopBar(
                onBack = { state.eventSink(CartEvent.Back) }
            )
        },
        bottomBar = {
            CartSummary(
                total = state.total,
                itemCount = state.itemCount,
                onCheckout = { }
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            items(
                items = state.items,
                key = { it.id },
                contentType = { "product" }
            ) { item ->
                CartItemCard(
                    item = item,
                    onEvent = state.eventSink
                )
            }
        }
    }
}


@Composable
private fun CartTopBar(
    onBack: () -> Unit
) {
    CenterAlignedTopAppBar(
        title = {
            Text(stringResource(Res.string.cart))
        },
        navigationIcon = {
            BackIconButton(onClick = onBack)
        },
    )
}