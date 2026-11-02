package com.nesyou.popli.ui.home.sell

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.demo_publish_hint
import com.nesyou.popli.resources.ic_check_circle
import com.nesyou.popli.resources.listing_published
import com.nesyou.popli.ui.core.theme.SCREEN_CONTENT_PADDING
import com.nesyou.popli.ui.home.components.SellBottomBar
import com.nesyou.popli.ui.home.components.SellDeliveryDetails
import com.nesyou.popli.ui.home.components.SellHeading
import com.nesyou.popli.ui.home.components.SellItemDetails
import com.nesyou.popli.ui.home.components.SellPriceDetails
import com.nesyou.popli.ui.home.components.SellReviewDetails
import com.nesyou.popli.ui.home.components.SellSellingMethod
import com.nesyou.popli.ui.home.components.SellTopBar
import com.nesyou.popli.ui.navigation.SellScreen
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.screen.Screen
import com.slack.circuit.runtime.ui.Ui
import com.slack.circuit.runtime.ui.ui
import me.tatarka.inject.annotations.Inject

@Inject
class SellUiFactory : Ui.Factory {
    override fun create(screen: Screen, context: CircuitContext): Ui<*>? =
        when (screen) {
            is SellScreen ->
                ui<SellState> { state, modifier -> SellUi(state = state, modifier = modifier) }

            else -> null
        }
}

@Composable
fun SellUi(state: SellState, modifier: Modifier = Modifier) {
    Scaffold(
        modifier = modifier.fillMaxSize().imePadding(),
        topBar = { SellTopBar(state = state) },
        bottomBar = { SellBottomBar(state = state) },
    ) { padding ->
        Column(
            modifier =
                Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(SCREEN_CONTENT_PADDING),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            when (state.step) {
                1 -> SellItemDetails(state = state)
                2 -> SellSellingMethod(state = state)
                3 -> SellDeliveryDetails(state = state)
                4 -> SellPriceDetails(state = state)
                5 -> SellReviewDetails(state = state)
                else ->
                    SellHeading(
                        icon = Res.drawable.ic_check_circle,
                        title = Res.string.listing_published,
                        subtitle = Res.string.demo_publish_hint,
                    )
            }
        }
    }
}
