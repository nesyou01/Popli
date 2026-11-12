package com.nesyou.popli.ui.profile.shop

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nesyou.popli.domain.models.ImmutableList
import com.nesyou.popli.domain.user.repositories.ProfileRepository
import com.nesyou.popli.ui.navigation.EditProfileScreen
import com.nesyou.popli.ui.navigation.MyShopScreen
import com.nesyou.popli.ui.navigation.SellScreen
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.Navigator
import com.slack.circuit.runtime.presenter.Presenter
import com.slack.circuit.runtime.screen.Screen
import me.tatarka.inject.annotations.Assisted
import me.tatarka.inject.annotations.Inject

@Inject
class ShopPresenter(
    private val repository: ProfileRepository,
    @Assisted private val navigator: Navigator,
) : Presenter<ShopState> {
    @Composable
    override fun present(): ShopState {
        val profile by remember(repository::observeStoredProfile)
            .collectAsStateWithLifecycle(null)
        var tabIndex by rememberSaveable { mutableIntStateOf(0) }
        var filterIndex by rememberSaveable { mutableIntStateOf(0) }
        val tab = ShopTab.entries[tabIndex]
        val filter = ShopFilter.entries[filterIndex]
        val products = when (tab) {
            ShopTab.Items -> sampleShopProducts.filter { !it.isAuction }
            ShopTab.Auctions -> sampleShopProducts.filter { it.isAuction }
            ShopTab.Reviews -> emptyList()
            ShopTab.Sold -> sampleShopProducts.filter { it.status == ShopProductStatus.Sold }
        }

        fun matches(product: ShopProduct, selected: ShopFilter): Boolean = when (selected) {
            ShopFilter.All -> true
            ShopFilter.Active -> product.status == ShopProductStatus.Active
            ShopFilter.Sold -> product.status == ShopProductStatus.Sold
            ShopFilter.Drafts -> product.status == ShopProductStatus.Draft
        }

        return ShopState(
            profile = profile?.user,
            tab = tab,
            filter = filter,
            products = ImmutableList(products.filter { matches(product = it, selected = filter) }),
            counts = ImmutableList(ShopFilter.entries.map { selected -> products.count { matches(product = it, selected = selected) } }),
        ) { event ->
            when (event) {
                ShopEvent.Back -> navigator.pop()
                ShopEvent.EditShop -> navigator.goTo(EditProfileScreen)
                ShopEvent.ListItem -> navigator.goTo(SellScreen)
                is ShopEvent.TabSelected -> Snapshot.withMutableSnapshot {
                    tabIndex = event.tab.ordinal
                    filterIndex = 0
                }
                is ShopEvent.FilterSelected -> filterIndex = event.filter.ordinal
            }
        }
    }
}

@Inject
class ShopPresenterFactory(private val presenter: (Navigator) -> ShopPresenter) : Presenter.Factory {
    override fun create(screen: Screen, navigator: Navigator, context: CircuitContext): Presenter<*>? =
        if (screen is MyShopScreen) presenter(navigator) else null
}
