package com.nesyou.popli.ui.home.home

import com.nesyou.popli.data.home.paging.HomeFeedPager
import com.nesyou.popli.domain.favorites.models.FavoritesFilter
import com.nesyou.popli.domain.favorites.models.FavoritesPage
import com.nesyou.popli.domain.favorites.repositories.FavoritesRepository
import com.nesyou.popli.domain.home.models.HomeFeedItem
import com.nesyou.popli.domain.home.models.Seller
import com.nesyou.popli.ui.home.sell.PresenterHomeRepositoryFake
import com.nesyou.popli.ui.navigation.HomeScreen
import com.nesyou.popli.ui.navigation.ProductDetailsScreen
import com.slack.circuit.test.FakeNavigator
import com.slack.circuit.test.test
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class HomePresenterTest {
    @Test
    fun fixedPriceProductClickOpensProductDetails() = runTest {
        val home = PresenterHomeRepositoryFake()
        val navigator = FakeNavigator(HomeScreen)
        val favorites = object : FavoritesRepository {
            override suspend fun getFavorites(page: Int, perPage: Int, filter: FavoritesFilter): FavoritesPage = error("unused")
            override suspend fun setAuctionFavorite(auctionId: Long, isFavorite: Boolean) = Unit
            override suspend fun setProductFavorite(productId: Long, isFavorite: Boolean) = Unit
        }
        HomePresenter(navigator, HomeFeedPager(home), favorites, home).test {
            awaitItem().eventSink(HomeEvent.OpenProduct(product()))
            assertEquals(ProductDetailsScreen, navigator.awaitNextScreen())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun savingFixedPriceProductUpdatesFeedFavoriteState() = runTest {
        val home = PresenterHomeRepositoryFake()
        val repository = object : FavoritesRepository {
            override suspend fun getFavorites(page: Int, perPage: Int, filter: FavoritesFilter): FavoritesPage = error("unused")
            override suspend fun setAuctionFavorite(auctionId: Long, isFavorite: Boolean) = error("Fixed-price items must use product favorites")
            override suspend fun setProductFavorite(productId: Long, isFavorite: Boolean) = Unit
        }
        val presenter = HomePresenter(FakeNavigator(HomeScreen), HomeFeedPager(home), repository, home)
        presenter.test {
            val state = awaitItem()
            state.eventSink(HomeEvent.FavoriteChanged(product(), true))
            runCurrent()
            var updated = awaitItem()
            while (updated.favorites.isEmpty()) updated = awaitItem()
            assertEquals(true, updated.favorites[10L])
            updated.eventSink(HomeEvent.FavoriteChanged(product(), false))
            runCurrent()
            var removed = awaitItem()
            while (removed.favorites[10L] != false) removed = awaitItem()
            assertEquals(false, removed.favorites[10L])
            cancelAndIgnoreRemainingEvents()
        }
    }

    private fun product() = HomeFeedItem(
        id = 1, productId = 10, sellingMethod = "fixed_price", auctionId = null, offerId = 20,
        title = "Watch", imageUrl = null, priceMinor = 100, currency = "MAD", bidCount = null,
        endsAt = null, isFavorited = false, seller = Seller(1, "seller", "", null),
    )
}
