package com.nesyou.popli.ui.profile.saved

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.nesyou.popli.ui.navigation.SavedItemsScreen
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.Navigator
import com.slack.circuit.runtime.presenter.Presenter
import com.slack.circuit.runtime.screen.Screen
import me.tatarka.inject.annotations.Assisted
import me.tatarka.inject.annotations.Inject

@Inject
class SavedItemsPresenter(
    @Assisted private val navigator: Navigator
) : Presenter<SavedItemsState> {

    @Composable
    override fun present(): SavedItemsState {
        var items by remember { mutableStateOf(savedItemsSamples()) }
        var filter by remember { mutableIntStateOf(0) }
        var showDemo by remember { mutableStateOf(false) }

        return SavedItemsState(
            items = items,
            filter = filter,
            showDemo = showDemo
        ) { event ->
            when (event) {
                SavedItemsEvent.Back -> navigator.pop()
                is SavedItemsEvent.Filter -> filter = event.value
                is SavedItemsEvent.Remove -> items = items.filterNot { it.id == event.id }
                is SavedItemsEvent.Action -> {
                    val selected = items.first { it.id == event.id }
                    if (selected.isAuction) showDemo = true
                    else items = items.map { if (it.id == event.id) it.copy(inCart = true) else it }
                }
            }
        }
    }
}

@Inject
class SavedItemsPresenterFactory(private val presenter: (Navigator) -> SavedItemsPresenter) :
    Presenter.Factory {
    override fun create(
        screen: Screen,
        navigator: Navigator,
        context: CircuitContext
    ): Presenter<*>? =
        if (screen is SavedItemsScreen) presenter(navigator) else null
}
