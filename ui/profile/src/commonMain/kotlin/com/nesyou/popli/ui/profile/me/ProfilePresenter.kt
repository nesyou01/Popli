package com.nesyou.popli.ui.profile.me

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.nesyou.popli.domain.user.models.ProfileOverview
import com.nesyou.popli.domain.user.repositories.ProfileRepository
import com.nesyou.popli.ui.navigation.AddressesScreen
import com.nesyou.popli.ui.navigation.HelpSupportScreen
import com.nesyou.popli.ui.navigation.MyBidsScreen
import com.nesyou.popli.ui.navigation.MyOrdersScreen
import com.nesyou.popli.ui.navigation.MyReviewsScreen
import com.nesyou.popli.ui.navigation.ProfileScreen
import com.nesyou.popli.ui.navigation.SavedItemsScreen
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.Navigator
import com.slack.circuit.runtime.presenter.Presenter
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
        var profile by remember { mutableStateOf<ProfileOverview?>(null) }
        var profileLoading by remember { mutableStateOf(true) }
        var profileError by remember { mutableStateOf(false) }
        var profileAttempt by remember { mutableIntStateOf(0) }

        LaunchedEffect(profileAttempt) {
            profileLoading = true
            profileError = false

            try {
                profile = repository.getProfile()
            } catch (_: Exception) {
                profileError = true
            } finally {
                profileLoading = false
            }
        }

        return ProfileState(
            data = profile,
            isLoadingProfile = profileLoading,
            hasProfileError = profileError,
        ) { event ->
            when (event) {
                ProfileEvent.HelpSupport -> navigator.goTo(HelpSupportScreen)
                ProfileEvent.Addresses -> navigator.goTo(AddressesScreen)
                ProfileEvent.MyReviews -> navigator.goTo(MyReviewsScreen)
                ProfileEvent.MyOrders -> navigator.goTo(MyOrdersScreen)
                ProfileEvent.MyBids -> navigator.goTo(MyBidsScreen)
                ProfileEvent.SavedItems -> { navigator.goTo(SavedItemsScreen) }
                ProfileEvent.RetryProfile -> if (!profileLoading) profileAttempt++
                ProfileEvent.EditProfile,




                ProfileEvent.ReturnsDisputes,

                ProfileEvent.PaymentsPayouts,
                ProfileEvent.TermsPolicies,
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
