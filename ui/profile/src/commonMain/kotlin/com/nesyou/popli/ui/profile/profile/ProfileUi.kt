package com.nesyou.popli.ui.profile.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.empty_collection
import com.nesyou.popli.ui.navigation.ProfileScreen
import com.nesyou.popli.ui.profile.components.ProfileActions
import com.nesyou.popli.ui.profile.components.ProfileHeader
import com.nesyou.popli.ui.profile.components.ProfileListingCard
import com.nesyou.popli.ui.profile.components.ProfileMenus
import com.nesyou.popli.ui.profile.components.ProfileStats
import com.nesyou.popli.ui.profile.components.ProfileTabs
import com.nesyou.popli.ui.profile.components.ReviewCard
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.screen.Screen
import com.slack.circuit.runtime.ui.Ui
import com.slack.circuit.runtime.ui.ui
import me.tatarka.inject.annotations.Inject
import org.jetbrains.compose.resources.stringResource

@Inject
class ProfileUiFactory : Ui.Factory {
    override fun create(screen: Screen, context: CircuitContext): Ui<*>? = when (screen) {
        is ProfileScreen -> ui<ProfileState> { state, modifier ->
            ProfileUi(
                state = state,
                modifier = modifier
            )
        }

        else -> null
    }
}

@Composable
fun ProfileUi(state: ProfileState, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier
    ) {
        LazyColumn(
            contentPadding = PaddingValues(
                horizontal = 16.dp,
                vertical = 14.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                ProfileHeader(onAction = { })
            }

            item { ProfileStats() }

            item {
                ProfileActions(
                    onAction = { }
                )
            }

            item {
                ProfileTabs(
                    selectedTab = state.selectedTab,
                    onSelect = { state.eventSink(ProfileEvent.SelectTab(it)) }
                )
            }

            val listings = when (state.selectedTab) {
                1 -> state.listings.filter { it.sold }
                2 -> state.listings.filter { it.id in state.favorites }
                3 -> state.listings.take(2)
                4 -> emptyList()
                else -> state.listings
            }

            if (state.selectedTab == 4) {
                item { ReviewCard() }
            } else if (listings.isEmpty()) {
                item {
                    Text(
                        text = stringResource(Res.string.empty_collection),
                        modifier = Modifier.padding(24.dp)
                    )
                }
            } else {
                listings.chunked(3).forEach { row ->
                    item(key = row.first().id) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            row.forEach { listing ->
                                ProfileListingCard(
                                    listing = listing,
                                    favorite = listing.id in state.favorites,
                                    onFavorite = {
                                        state.eventSink(
                                            ProfileEvent.ToggleFavorite(
                                                listing.id
                                            )
                                        )
                                    },
                                    onMore = { },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                }
            }
            item {
                ProfileMenus(
                    onAction = { }
                )
            }
        }
    }
}
