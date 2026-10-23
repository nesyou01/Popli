package com.nesyou.popli.ui.browse

import androidx.compose.runtime.Composable
import com.nesyou.popli.data.core.scopes.ActivityScope
import com.nesyou.popli.ui.navigation.AuctionListingsScreen
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.Navigator
import com.slack.circuit.runtime.presenter.Presenter
import com.slack.circuit.runtime.screen.Screen
import com.slack.circuit.runtime.ui.Ui
import me.tatarka.inject.annotations.Assisted
import me.tatarka.inject.annotations.Inject
import me.tatarka.inject.annotations.IntoSet
import me.tatarka.inject.annotations.Provides

@Inject
class AuctionListingsPresenter(
    @Assisted private val navigator: Navigator,
    @Assisted private val category: String,
) : Presenter<AuctionListingsState> {
    @Composable
    override fun present() = AuctionListingsState(category = category) { navigator.pop() }
}

@Inject
class AuctionListingsPresenterFactory(
    private val presenter: (Navigator, String) -> AuctionListingsPresenter,
) : Presenter.Factory {
    override fun create(screen: Screen, navigator: Navigator, context: CircuitContext): Presenter<*>? =
        when (screen) {
            is AuctionListingsScreen -> presenter(navigator, screen.category)
            else -> null
        }
}

interface UiBrowseComponent {
    @Provides @IntoSet @ActivityScope
    fun ui(impl: AuctionListingsUiFactory): Ui.Factory = impl

    @Provides @IntoSet @ActivityScope
    fun presenter(impl: AuctionListingsPresenterFactory): Presenter.Factory = impl
}
