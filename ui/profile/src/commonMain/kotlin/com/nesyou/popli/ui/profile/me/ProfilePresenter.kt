package com.nesyou.popli.ui.profile.me

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.nesyou.popli.domain.user.repositories.ProfileRepository
import com.nesyou.popli.ui.common.components.rememberScreenData
import com.nesyou.popli.ui.navigation.AddressesScreen
import com.nesyou.popli.ui.navigation.EditProfileScreen
import com.nesyou.popli.ui.navigation.HelpSupportScreen
import com.nesyou.popli.ui.navigation.MyBidsScreen
import com.nesyou.popli.ui.navigation.MyOrdersScreen
import com.nesyou.popli.ui.navigation.MyReviewsScreen
import com.nesyou.popli.ui.navigation.ProfileScreen
import com.nesyou.popli.ui.navigation.ProfileUpdatedResult
import com.nesyou.popli.ui.navigation.SavedItemsScreen
import com.nesyou.popli.ui.navigation.TermsPoliciesScreen
import com.slack.circuit.retained.rememberRetained
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.Navigator
import com.slack.circuit.runtime.presenter.Presenter
import com.slack.circuit.runtime.rememberAnsweringNavigator
import com.slack.circuit.runtime.screen.Screen
import me.tatarka.inject.annotations.Assisted
import me.tatarka.inject.annotations.Inject

@Inject
class ProfilePresenter(
    private val repository: ProfileRepository,
    @Assisted private val navigator: Navigator,
) : Presenter<ProfileState> {
    @Composable
    override fun present(): ProfileState {
        var revision by rememberRetained { mutableStateOf(0) }
        val editNavigator = rememberAnsweringNavigator<ProfileUpdatedResult>(navigator) { revision++ }
        val profile = rememberScreenData(key1 = revision) { repository.getProfile() }

        return ProfileState(
            data = profile.data,
            isLoadingProfile = profile.isLoading,
            hasProfileError = profile.hasError,
        ) { event ->
            when (event) {
                ProfileEvent.TermsPolicies -> navigator.goTo(TermsPoliciesScreen)
                ProfileEvent.HelpSupport -> navigator.goTo(HelpSupportScreen)
                ProfileEvent.Addresses -> navigator.goTo(AddressesScreen)
                ProfileEvent.MyReviews -> navigator.goTo(MyReviewsScreen)
                ProfileEvent.MyOrders -> navigator.goTo(MyOrdersScreen)
                ProfileEvent.MyBids -> navigator.goTo(MyBidsScreen)
                ProfileEvent.SavedItems -> navigator.goTo(SavedItemsScreen)
                ProfileEvent.RetryProfile -> profile.retry()
                ProfileEvent.EditProfile -> editNavigator.goTo(EditProfileScreen)

                ProfileEvent.ReturnsDisputes,
                ProfileEvent.PaymentsPayouts,
                ProfileEvent.LogOut -> Unit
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
