package com.nesyou.popli.ui.profile.me

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nesyou.popli.domain.user.repositories.AuthRepository
import com.nesyou.popli.domain.user.repositories.ProfileRepository
import com.nesyou.popli.ui.navigation.AddressesScreen
import com.nesyou.popli.ui.navigation.EditProfileScreen
import com.nesyou.popli.ui.navigation.HelpSupportScreen
import com.nesyou.popli.ui.navigation.MyBidsScreen
import com.nesyou.popli.ui.navigation.MyOrdersScreen
import com.nesyou.popli.ui.navigation.MyReviewsScreen
import com.nesyou.popli.ui.navigation.MyShopScreen
import com.nesyou.popli.ui.navigation.ProfileScreen
import com.nesyou.popli.ui.navigation.SavedItemsScreen
import com.nesyou.popli.ui.navigation.SellScreen
import com.nesyou.popli.ui.navigation.TermsPoliciesScreen
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.Navigator
import com.slack.circuit.runtime.presenter.Presenter
import com.slack.circuit.runtime.screen.Screen
import kotlinx.coroutines.launch
import me.tatarka.inject.annotations.Assisted
import me.tatarka.inject.annotations.Inject

@Inject
class ProfilePresenter(
    private val repository: ProfileRepository,
    private val authRepository: AuthRepository,
    @Assisted private val navigator: Navigator,
) : Presenter<ProfileState> {
    @Composable
    override fun present(): ProfileState {
        val profile by remember(repository::observeStoredProfile)
            .collectAsStateWithLifecycle(null)
        val scope = rememberCoroutineScope()

        return ProfileState(
            data = profile,
        ) { event ->
            when (event) {
                ProfileEvent.MyShop -> navigator.goTo(MyShopScreen)
                ProfileEvent.ListItem -> navigator.goTo(SellScreen)
                ProfileEvent.TermsPolicies -> navigator.goTo(TermsPoliciesScreen)
                ProfileEvent.HelpSupport -> navigator.goTo(HelpSupportScreen)
                ProfileEvent.Addresses -> navigator.goTo(AddressesScreen)
                ProfileEvent.MyReviews -> navigator.goTo(MyReviewsScreen)
                ProfileEvent.MyOrders -> navigator.goTo(MyOrdersScreen)
                ProfileEvent.MyBids -> navigator.goTo(MyBidsScreen)
                ProfileEvent.SavedItems -> navigator.goTo(SavedItemsScreen)
                ProfileEvent.RetryProfile -> Unit
                ProfileEvent.EditProfile -> navigator.goTo(EditProfileScreen)
                ProfileEvent.LogOut -> scope.launch { authRepository.logout() }

                ProfileEvent.ReturnsDisputes,
                ProfileEvent.PaymentsPayouts -> Unit
            }
        }
    }
}

@Inject
class ProfilePresenterFactory(
    private val presenter: (Navigator) -> ProfilePresenter,
) : Presenter.Factory {
    override fun create(
        screen: Screen,
        navigator: Navigator,
        context: CircuitContext
    ): Presenter<*>? =
        if (screen is ProfileScreen) presenter(navigator) else null
}
