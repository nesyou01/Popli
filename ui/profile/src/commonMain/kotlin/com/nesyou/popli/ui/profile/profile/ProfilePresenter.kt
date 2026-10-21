package com.nesyou.popli.ui.profile.profile

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.nesyou.popli.ui.navigation.ProfileScreen
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.Navigator
import com.slack.circuit.runtime.presenter.Presenter
import com.slack.circuit.runtime.screen.Screen
import me.tatarka.inject.annotations.Inject

@Inject
class ProfilePresenter : Presenter<ProfileState> {
    @Composable
    override fun present(): ProfileState {
        var selectedTab by remember { mutableStateOf(0) }
        var favorites by remember { mutableStateOf(emptySet<Int>()) }

        return ProfileState(
            selectedTab = selectedTab,
            favorites = favorites,
        ) { event ->
            when (event) {
                is ProfileEvent.SelectTab -> selectedTab = event.index
                is ProfileEvent.ToggleFavorite -> favorites = if (event.id in favorites) favorites - event.id else favorites + event.id
            }
        }
    }
}

@Inject
class ProfilePresenterFactory(
    private val presenter: () -> ProfilePresenter,
) : Presenter.Factory {
    override fun create(screen: Screen, navigator: Navigator, context: CircuitContext): Presenter<*>? =
        if (screen is ProfileScreen) presenter() else null
}
