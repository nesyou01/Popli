package com.nesyou.popli.ui.home.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nesyou.popli.ui.home.components.AuctionGrid
import com.nesyou.popli.ui.home.components.CategoryStrip
import com.nesyou.popli.ui.home.components.EndingSoonSection
import com.nesyou.popli.ui.home.components.LiveShowsSection
import com.nesyou.popli.ui.navigation.HomeScreen
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.screen.Screen
import com.slack.circuit.runtime.ui.Ui
import com.slack.circuit.runtime.ui.ui
import me.tatarka.inject.annotations.Inject

@Inject
class HomeUiFactory : Ui.Factory {
    override fun create(screen: Screen, context: CircuitContext): Ui<*>? = when (screen) {
        is HomeScreen -> ui<HomeState> { state, modifier -> HomeUi(state, modifier) }
        else -> null
    }
}

@Composable
fun HomeUi(state: HomeState, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        LazyColumn(
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            item { CategoryStrip() }
            item { LiveShowsSection() }
            item { AuctionGrid() }
            item { EndingSoonSection() }
            item { LiveShowsSection(recommended = true) }
        }
    }
}
