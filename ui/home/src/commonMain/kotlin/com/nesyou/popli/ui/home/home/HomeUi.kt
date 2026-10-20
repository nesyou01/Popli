package com.nesyou.popli.ui.home.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.no_listings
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
import org.jetbrains.compose.resources.stringResource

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
        modifier = modifier,
    ) {
        LazyColumn(
            contentPadding = PaddingValues(bottom = 24.dp, top = 12.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            item {
                CategoryStrip(
                    categories = state.categories, selectedCategoryId = state.selectedCategoryId,
                    onCategorySelected = { state.eventSink(HomeEvent.CategorySelected(it)) })
            }

            when {
                state.isLoading -> item { CircularProgressIndicator() }

                else -> state.data?.let { data ->
                    if (data.liveNow.isNotEmpty()) item { LiveShowsSection(shows = data.liveNow) }
                    if (data.auctionsForYou.isNotEmpty()) item { AuctionGrid(auctions = data.auctionsForYou) }
                    if (data.endingSoon.isNotEmpty()) item { EndingSoonSection(auctions = data.endingSoon) }
                    if (data.recommendedLiveShows.isNotEmpty()) item {
                        LiveShowsSection(
                            shows = data.recommendedLiveShows,
                            recommended = true
                        )
                    }
                    if (data.liveNow.isEmpty() && data.auctionsForYou.isEmpty() && data.endingSoon.isEmpty() && data.recommendedLiveShows.isEmpty()) {
                        item { Text(stringResource(Res.string.no_listings)) }
                    }
                }
            }
        }
    }
}
