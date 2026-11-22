package com.nesyou.popli.ui.profile.saved

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.paging.cachedIn
import com.nesyou.popli.data.catalog.paging.FavoritesPager
import com.nesyou.popli.domain.favorites.models.FavoriteCounts
import com.nesyou.popli.domain.favorites.models.FavoriteType
import com.nesyou.popli.domain.favorites.models.FavoritesFilter
import com.nesyou.popli.domain.favorites.repositories.FavoritesRepository
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.purchase_unavailable
import com.nesyou.popli.ui.common.utils.localizedMessage
import com.nesyou.popli.ui.navigation.AuctionDetailsScreen
import com.nesyou.popli.ui.navigation.SavedItemsScreen
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.Navigator
import com.slack.circuit.runtime.presenter.Presenter
import com.slack.circuit.runtime.screen.Screen
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import me.tatarka.inject.annotations.Assisted
import me.tatarka.inject.annotations.Inject
import org.jetbrains.compose.resources.getString

@Inject
class SavedItemsPresenter(
    @Assisted private val navigator: Navigator,
    private val favoritesPager: FavoritesPager,
    private val repository: FavoritesRepository,
) : Presenter<SavedItemsState> {

    @Composable
    override fun present(): SavedItemsState {
        var filter by remember { mutableStateOf(FavoritesFilter.All) }
        var counts by remember { mutableStateOf(FavoriteCounts(all = 0, auctions = 0, products = 0)) }
        var removing by remember { mutableStateOf(emptySet<String>()) }
        var error by remember { mutableStateOf<String?>(null) }
        val scope = rememberCoroutineScope()
        var generation by remember { mutableIntStateOf(0) }
        val items = key(filter, generation) {
            val pagingScope = rememberCoroutineScope()
            remember {
                favoritesPager(
                    filter = filter,
                    onCountsChanged = { counts = it },
                ).flow.cachedIn(pagingScope)
            }
        }

        return SavedItemsState(
            items = items,
            filter = filter,
            counts = counts,
            removing = removing,
            error = error,
        ) { event ->
            when (event) {
                SavedItemsEvent.Back -> navigator.pop()
                SavedItemsEvent.DismissError -> error = null
                is SavedItemsEvent.Filter -> filter = event.value
                is SavedItemsEvent.Remove -> {
                    val item = event.item
                    if (item.savedKey !in removing) {
                        removing = removing + item.savedKey
                        scope.launch {
                            error = null
                            try {
                                when (item.type) {
                                    FavoriteType.Auction -> repository.setAuctionFavorite(
                                        auctionId = item.id.toString(),
                                        isFavorite = false,
                                    )
                                    FavoriteType.Product -> repository.setProductFavorite(
                                        productId = item.productId.toString(),
                                        isFavorite = false,
                                    )
                                }
                                generation++
                            } catch (exception: CancellationException) {
                                throw exception
                            } catch (exception: Exception) {
                                error = exception.localizedMessage()
                            } finally {
                                removing = removing - item.savedKey
                            }
                        }
                    }
                }
                is SavedItemsEvent.Action -> {
                    if (event.item.canView) {
                        when (event.item.type) {
                            FavoriteType.Auction -> navigator.goTo(AuctionDetailsScreen(auctionId = event.item.id.toString()))
                            FavoriteType.Product -> scope.launch {
                                error = getString(Res.string.purchase_unavailable)
                            }
                        }
                    }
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
        context: CircuitContext,
    ): Presenter<*>? =
        if (screen is SavedItemsScreen) presenter(navigator) else null
}
