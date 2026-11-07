package com.nesyou.popli.ui.profile.me

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nesyou.popli.ui.common.components.ProfileHeader
import com.nesyou.popli.ui.common.components.ProfileStats
import com.nesyou.popli.ui.navigation.ProfileScreen
import com.nesyou.popli.ui.profile.components.ProfileActions
import com.nesyou.popli.ui.profile.components.ProfileError
import com.nesyou.popli.ui.profile.components.ProfileMenus
import com.nesyou.popli.ui.profile.components.profileHeaderLoadingSkeleton
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.screen.Screen
import com.slack.circuit.runtime.ui.Ui
import com.slack.circuit.runtime.ui.ui
import me.tatarka.inject.annotations.Inject

@Inject
class ProfileUiFactory : Ui.Factory {
    override fun create(screen: Screen, context: CircuitContext): Ui<*>? = when (screen) {
        is ProfileScreen -> ui<ProfileState> { state, modifier ->
            ProfileUi(state = state, modifier = modifier)
        }

        else -> null
    }
}

@Composable
fun ProfileUi(
    state: ProfileState,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
    ) {
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            val profile = state.data?.user

            if (state.isLoadingProfile && profile == null) {
                profileHeaderLoadingSkeleton()
            } else if (state.hasProfileError) {
                item(key = "profileError") {
                    ProfileError(
                        onRetry = { state.eventSink(ProfileEvent.RetryProfile) }
                    )
                }
            } else if (profile != null) {
                item(key = "header") {
                    ProfileHeader(
                        profile = profile,
                        onChangePhoto = { }
                    )
                }

                item(key = "stats") {
                    ProfileStats(profile)
                }
            }

            item(key = "actions") {
                ProfileActions(
                    onListItem = { },
                    onMyShop = { },
                )
            }

            item(key = "menus") {
                ProfileMenus(
                    eventSink = state.eventSink,
                )
            }
        }
    }
}
