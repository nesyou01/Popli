package com.nesyou.popli.ui.profile.bids

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.nesyou.popli.domain.favorites.models.Favorite
import com.nesyou.popli.ui.navigation.MyBidsScreen
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.Navigator
import com.slack.circuit.runtime.presenter.Presenter
import com.slack.circuit.runtime.screen.Screen
import me.tatarka.inject.annotations.Assisted
import me.tatarka.inject.annotations.Inject

@Inject
class MyBidsPresenter(@Assisted private val navigator: Navigator) : Presenter<MyBidsState> {

    @Composable
    override fun present(): MyBidsState {

        val items = remember { sampleBids() }
        var filter by remember { mutableStateOf(0) }
        var selectedItem by remember { mutableStateOf<Favorite?>(null) }
        return MyBidsState(
            items = items,
            selectedFilter = filter,
            selectedItem = selectedItem,
        ) { event ->
            when (event) {
                MyBidsEvent.Back -> navigator.pop()
                is MyBidsEvent.Filter -> filter = event.index
                is MyBidsEvent.Inspect -> selectedItem = event.item
            }
        }
    }
}

@Inject
class MyBidsPresenterFactory(private val presenter: (Navigator) -> MyBidsPresenter) :
    Presenter.Factory {
    override fun create(
        screen: Screen,
        navigator: Navigator,
        context: CircuitContext
    ): Presenter<*>? =
        if (screen is MyBidsScreen) presenter(navigator) else null
}
