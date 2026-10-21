package com.nesyou.popli.ui.explore

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.new_arrivals
import com.nesyou.popli.resources.trending_now
import com.nesyou.popli.ui.explore.components.Banner
import com.nesyou.popli.ui.explore.components.CategoryGrid
import com.nesyou.popli.ui.explore.components.ListingSection
import com.nesyou.popli.ui.explore.components.SearchTextField
import com.nesyou.popli.ui.explore.components.TopSellers
import com.nesyou.popli.ui.explore.components.exploreListings
import com.nesyou.popli.ui.explore.components.exploreLoadingSkeleton
import com.nesyou.popli.ui.navigation.ExploreScreen
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.screen.Screen
import com.slack.circuit.runtime.ui.Ui
import com.slack.circuit.runtime.ui.ui
import me.tatarka.inject.annotations.Inject

@Inject
class ExploreUiFactory : Ui.Factory {
    override fun create(screen: Screen, context: CircuitContext): Ui<*>? = when (screen) {
        is ExploreScreen -> ui<ExploreState> { state, modifier -> ExploreUi(state, modifier) }
        else -> null
    }
}

@Composable
fun ExploreUi(state: ExploreState, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        LazyColumn(
            contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            if (state.isLoading) {
                exploreLoadingSkeleton()
            } else {
                item {
                    SearchTextField()
                }

                item {
                    Banner(
                        onBrowse = {
                        }
                    )
                }

                item {
                    ListingSection(
                        title = Res.string.trending_now,
                        listings = exploreListings
                    )
                }

                item {
                    CategoryGrid(
                        onCategorySelected = {
                            state.eventSink(ExploreEvent.CategorySelected(it))
                        }
                    )
                }
                item { TopSellers() }

                item {
                    ListingSection(
                        title = Res.string.new_arrivals,
                        listings = exploreListings
                    )
                }
            }
        }
    }
}
