package com.nesyou.popli.ui.explore

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.new_arrivals
import com.nesyou.popli.resources.trending_now
import com.nesyou.popli.ui.core.components.SearchTextField
import com.nesyou.popli.ui.explore.components.Banner
import com.nesyou.popli.ui.explore.components.CategoryGrid
import com.nesyou.popli.ui.explore.components.ListingSection
import com.nesyou.popli.ui.explore.components.TopSellers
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
    val data = state.data

    Surface(
        modifier = modifier
    ) {
        LazyColumn(
            contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            item(key = "search", contentType = "search") {
                SearchTextField(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    value = state.query,
                    onValueChange = { state.eventSink(ExploreEvent.Search(it)) }
                )
            }

            if (state.isLoading) {
                exploreLoadingSkeleton()
            } else if (data != null) {
                item(key = "banner", contentType = "banner") {
                    Banner(
                        onBrowse = {
                            state.eventSink(ExploreEvent.Search(""))
                            state.eventSink(ExploreEvent.CategorySelected(null))
                        }
                    )
                }

                if (data.trendingAuctions.isNotEmpty()) {
                    item(key = "trending", contentType = "listings") {
                        ListingSection(
                            title = Res.string.trending_now,
                            listings = data.trendingAuctions
                        )
                    }
                }

                if (data.categories.isNotEmpty()) {
                    item(key = "categories", contentType = "categories") {
                        CategoryGrid(
                            categories = data.categories,
                            selectedCategoryId = state.selectedCategoryId,
                            onCategorySelected = {
                                state.eventSink(ExploreEvent.CategorySelected(it))
                            }
                        )
                    }
                }

                if (data.topSellers.isNotEmpty()) {
                    item(key = "sellers", contentType = "sellers") {
                        TopSellers(sellers = data.topSellers)
                    }
                }

                if (data.newArrivals.isNotEmpty()) {
                    item(key = "newArrivals", contentType = "listings") {
                        ListingSection(
                            title = Res.string.new_arrivals,
                            listings = data.newArrivals
                        )
                    }
                }
            }
        }
    }
}
