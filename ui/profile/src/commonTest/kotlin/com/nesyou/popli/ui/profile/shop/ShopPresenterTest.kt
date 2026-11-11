package com.nesyou.popli.ui.profile.shop

import androidx.lifecycle.compose.LocalLifecycleOwner
import com.nesyou.popli.ui.navigation.EditProfileScreen
import com.nesyou.popli.ui.navigation.MyShopScreen
import com.nesyou.popli.ui.navigation.SellScreen
import com.nesyou.popli.ui.profile.FakeProfileRepository
import com.nesyou.popli.ui.profile.resumedLifecycleOwner
import com.slack.circuit.test.FakeNavigator
import com.slack.circuit.test.test
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class ShopPresenterTest {
    @BeforeTest fun setUp() { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    @AfterTest fun tearDown() { Dispatchers.resetMain() }

    @Test
    fun filtersDummyProductsAndResetsFilterWhenChangingTabsWithoutFetchingProfile() = runTest {
        val repository = FakeProfileRepository()
        ShopPresenter(repository = repository, navigator = FakeNavigator(MyShopScreen)).test(
            LocalLifecycleOwner provides resumedLifecycleOwner(),
        ) {
            val initial = awaitItem()
            initial.eventSink(ShopEvent.FilterSelected(ShopFilter.Sold))
            var sold = awaitItem()
            while (sold.filter != ShopFilter.Sold) sold = awaitItem()
            assertTrue(sold.products.isNotEmpty())
            assertTrue(sold.products.all { it.status == ShopProductStatus.Sold })
            sold.eventSink(ShopEvent.TabSelected(ShopTab.Auctions))
            var auctions = awaitItem()
            while (auctions.tab != ShopTab.Auctions) auctions = awaitItem()
            assertEquals(ShopFilter.All, auctions.filter)
            assertTrue(auctions.products.all { it.isAuction })
            auctions.eventSink(ShopEvent.TabSelected(ShopTab.Reviews))
            var reviews = awaitItem()
            while (reviews.tab != ShopTab.Reviews) reviews = awaitItem()
            assertTrue(reviews.products.isEmpty())
            assertEquals(0, repository.getCalls)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun opensEditingAndListingFlows() = runTest {
        val navigator = FakeNavigator(MyShopScreen)
        ShopPresenter(repository = FakeProfileRepository(), navigator = navigator).test(
            LocalLifecycleOwner provides resumedLifecycleOwner(),
        ) {
            val state = awaitItem()
            state.eventSink(ShopEvent.EditShop)
            assertEquals(EditProfileScreen, navigator.awaitNextScreen())
            state.eventSink(ShopEvent.ListItem)
            assertEquals(SellScreen, navigator.awaitNextScreen())
            cancelAndIgnoreRemainingEvents()
        }
    }
}
