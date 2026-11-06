package com.nesyou.popli.ui.home.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.retain.retain
import androidx.compose.runtime.setValue
import androidx.paging.cachedIn
import com.nesyou.popli.data.home.paging.HomeFeedPager
import com.nesyou.popli.domain.favorites.repositories.FavoritesRepository
import com.nesyou.popli.domain.home.models.Category
import com.nesyou.popli.domain.home.models.Home
import com.nesyou.popli.domain.home.repositories.HomeRepository
import com.nesyou.popli.domain.models.ImmutableList
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.purchase_unavailable
import com.nesyou.popli.ui.common.utils.localizedMessage
import com.nesyou.popli.ui.navigation.AuctionListingsScreen
import com.nesyou.popli.ui.navigation.HomeScreen
import com.nesyou.popli.ui.navigation.ProductDetailsScreen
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
class HomePresenter(
    @Assisted private val navigator: Navigator,
    private val homeFeedPager: HomeFeedPager,
    private val favoritesRepository: FavoritesRepository,
    private val repository: HomeRepository
) : Presenter<HomeState> {

    @Composable
    override fun present(): HomeState {
        val scope = rememberCoroutineScope()
        val feed = remember { homeFeedPager().flow.cachedIn(scope) }
        var favorites by remember { mutableStateOf(emptyMap<Long, Boolean>()) }
        var updatingFavorites by remember { mutableStateOf(emptySet<Long>()) }
        var feedError by remember { mutableStateOf<String?>(null) }
        var home by retain { mutableStateOf<Home?>(null) }
        var categories by retain { mutableStateOf<ImmutableList<Category>?>(null) }
        var categoriesFailed by remember { mutableStateOf(false) }
        var categoryId by remember { mutableStateOf<Long?>(null) }
        var failed by remember { mutableStateOf(false) }
        var attempt by remember { mutableIntStateOf(0) }

        LaunchedEffect(attempt) {
            categoriesFailed = false
            try {
                categories = repository.getCategories()
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                categoriesFailed = true
            }
        }

        LaunchedEffect(categoryId, attempt) {
            failed = false
            try {
                home = repository.getHome(categoryId = categoryId)
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                failed = true
            }
        }

        return HomeState(
            feed = feed,
            favorites = favorites,
            feedError = feedError,
            data = home,
            categories = categories,
            selectedCategoryId = categoryId,
            hasHomeError = failed,
            hasCategoriesError = categoriesFailed
        ) { event ->
            when (event) {
                is HomeEvent.CategorySelected ->
                    categoryId = event.id

                is HomeEvent.OpenAuction -> navigator.goTo(com.nesyou.popli.ui.navigation.AuctionDetailsScreen(event.id))
                is HomeEvent.OpenProduct -> {
                    val auctionId = event.product.auctionId
                    if (event.product.sellingMethod == "auction" && auctionId != null) {
                        navigator.goTo(com.nesyou.popli.ui.navigation.AuctionDetailsScreen(auctionId))
                    } else if (event.product.sellingMethod == "fixed_price") {
                        navigator.goTo(ProductDetailsScreen)
                    } else {
                        scope.launch { feedError = getString(Res.string.purchase_unavailable) }
                    }
                }
                is HomeEvent.FavoriteChanged -> {
                    val product = event.product
                    if (product.productId !in updatingFavorites) {
                        updatingFavorites = updatingFavorites + product.productId
                        scope.launch {
                            try {
                                feedError = null
                                val auctionId = product.auctionId
                                if (product.sellingMethod == "auction" && auctionId != null) {
                                    favoritesRepository.setAuctionFavorite(auctionId, event.favorite)
                                } else {
                                    favoritesRepository.setProductFavorite(product.productId, event.favorite)
                                }
                                favorites = favorites + (product.productId to event.favorite)
                            } catch (exception: CancellationException) {
                                throw exception
                            } catch (exception: Exception) {
                                feedError = exception.localizedMessage()
                            } finally {
                                updatingFavorites = updatingFavorites - product.productId
                            }
                        }
                    }
                }
                HomeEvent.Retry -> attempt++

                is HomeEvent.SeeAllAuctions ->
                    navigator.goTo(
                        AuctionListingsScreen(
                            category = event.name,
                            categoryId = categoryId,
                            feed = event.feed,
                        )
                    )
            }
        }
    }
}

@Inject
class HomePresenterFactory(
    private val presenter: (Navigator) -> HomePresenter,
) : Presenter.Factory {

    override fun create(
        screen: Screen,
        navigator: Navigator,
        context: CircuitContext
    ): Presenter<*>? =
        if (screen is HomeScreen) presenter(navigator) else null

}
