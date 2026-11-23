package com.nesyou.popli.ui.home.home

import com.nesyou.popli.data.home.paging.HomeFeedPager
import com.nesyou.popli.domain.favorites.models.FavoritesFilter
import com.nesyou.popli.domain.favorites.models.FavoritesPage
import com.nesyou.popli.domain.favorites.repositories.FavoritesRepository
import com.nesyou.popli.domain.home.models.Home
import com.nesyou.popli.domain.home.models.HomeFeedItem
import com.nesyou.popli.domain.home.models.HomeFeedSeller
import com.nesyou.popli.domain.home.repositories.HomeRepository
import com.nesyou.popli.domain.models.ImmutableList
import com.nesyou.popli.ui.home.sell.PresenterHomeRepositoryFake
import com.nesyou.popli.ui.navigation.AuctionDetailsScreen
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
            override suspend fun setAuctionFavorite(auctionId: String, isFavorite: Boolean) = Unit
            override suspend fun setProductFavorite(productId: String, isFavorite: Boolean) = Unit
        }
        HomePresenter(navigator, HomeFeedPager(home), favorites, home).test {
            awaitItem().eventSink(HomeEvent.OpenProduct(product()))
            assertEquals(ProductDetailsScreen, navigator.awaitNextScreen())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun summaryAuctionClickPreservesStringAuctionId() = runTest {
        val home = PresenterHomeRepositoryFake()
        val navigator = FakeNavigator(HomeScreen)
        val favorites = object : FavoritesRepository {
            override suspend fun getFavorites(page: Int, perPage: Int, filter: FavoritesFilter): FavoritesPage = error("unused")
            override suspend fun setAuctionFavorite(auctionId: String, isFavorite: Boolean) = Unit
            override suspend fun setProductFavorite(productId: String, isFavorite: Boolean) = Unit
        }
        val auctionId = "01ARZ3NDEKTSV4RRFFQ69G5FAV"
        HomePresenter(navigator, HomeFeedPager(home), favorites, home).test {
            awaitItem().eventSink(
                HomeEvent.OpenProduct(product().copy(sellingMethod = "auction", auctionId = auctionId))
            )
            assertEquals(AuctionDetailsScreen(auctionId), navigator.awaitNextScreen())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun savingFixedPriceProductUpdatesFeedFavoriteState() = runTest {
        val home = PresenterHomeRepositoryFake()
        val repository = object : FavoritesRepository {
            override suspend fun getFavorites(page: Int, perPage: Int, filter: FavoritesFilter): FavoritesPage = error("unused")
            override suspend fun setAuctionFavorite(auctionId: String, isFavorite: Boolean) = error("Fixed-price items must use product favorites")
            override suspend fun setProductFavorite(productId: String, isFavorite: Boolean) = Unit
        }
        val presenter = HomePresenter(FakeNavigator(HomeScreen), HomeFeedPager(home), repository, home)
        presenter.test {
            val state = awaitItem()
            state.eventSink(HomeEvent.FavoriteChanged(product(), true))
            runCurrent()
            var updated = awaitItem()
            while (updated.favorites.isEmpty()) updated = awaitItem()
            assertEquals(true, updated.favorites["10"])
            updated.eventSink(HomeEvent.FavoriteChanged(product(), false))
            runCurrent()
            var removed = awaitItem()
            while (removed.favorites["10"] != false) removed = awaitItem()
            assertEquals(false, removed.favorites["10"])
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun categoryChangesReloadHomeAndRetryDoesNotReloadSuccessfulCategories() = runTest {
        val categoryRepository = PresenterHomeRepositoryFake()
        val categoryId = "01ARZ3NDEKTSV4RRFFQ69G5FAV"
        val requests = mutableListOf<String?>()
        var fail = true
        val repository = object : HomeRepository by categoryRepository {
            override suspend fun getHome(categoryId: String?): Home {
                requests += categoryId
                if (fail) error("Offline")
                return Home(
                    popularAuctions = ImmutableList(),
                    endingSoon = ImmutableList(),
                    serverTime = if (categoryId == null) "2026-11-23T12:00:00Z" else "2026-11-23T12:01:00Z",
                )
            }
        }
        val favorites = object : FavoritesRepository {
            override suspend fun getFavorites(page: Int, perPage: Int, filter: FavoritesFilter): FavoritesPage = error("unused")
            override suspend fun setAuctionFavorite(auctionId: String, isFavorite: Boolean) = Unit
            override suspend fun setProductFavorite(productId: String, isFavorite: Boolean) = Unit
        }
        HomePresenter(
            navigator = FakeNavigator(HomeScreen),
            homeFeedPager = HomeFeedPager(repository),
            favoritesRepository = favorites,
            repository = repository,
        ).test {
            var failed = awaitItem()
            while (!failed.hasHomeError || failed.categories == null) failed = awaitItem()
            fail = false
            failed.eventSink(HomeEvent.Retry)
            var loaded = awaitItem()
            while (loaded.data == null || loaded.hasHomeError) loaded = awaitItem()
            assertEquals("2026-11-23T12:00:00Z", loaded.data.serverTime)
            assertEquals(1, categoryRepository.allCategoryCalls)
            loaded.eventSink(HomeEvent.CategorySelected(categoryId))
            var selected = awaitItem()
            while (selected.data?.serverTime != "2026-11-23T12:01:00Z") selected = awaitItem()
            assertEquals(categoryId, selected.selectedCategoryId)
            assertEquals(listOf(null, null, categoryId), requests)
            assertEquals(1, categoryRepository.allCategoryCalls)
            cancelAndIgnoreRemainingEvents()
        }
    }

    private fun product() = HomeFeedItem(
        productId = "10", sellingMethod = "fixed_price", auctionId = null, offerId = "20",
        title = "Watch", imageUrl = null, priceMinor = 100, currency = "MAD", bidCount = null,
        endsAt = null, isFavorited = false, seller = HomeFeedSeller(id = "1", username = "seller", avatarUrl = ""),
    )
}
