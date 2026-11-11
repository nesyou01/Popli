package com.nesyou.popli.ui.profile.me

import androidx.lifecycle.compose.LocalLifecycleOwner
import com.nesyou.popli.domain.user.models.Profile
import com.nesyou.popli.domain.user.models.ProfileOverview
import com.nesyou.popli.ui.navigation.ProfileScreen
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
import kotlin.test.assertFalse

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class ProfilePresenterTest {
    @BeforeTest fun setUp() { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    @AfterTest fun tearDown() { Dispatchers.resetMain() }

    @Test
    fun displaysAndObservesLocalProfileWithoutFetching() = runTest {
        val repository = FakeProfileRepository()
        val profile = ProfileOverview(
            user = Profile(
                user = repository.user,
                isVerified = true,
                isTopSeller = true,
                rating = 4.8,
                reviewCount = 12,
                itemsForSaleCount = 3,
                itemsSoldCount = 7,
                followersCount = 27,
                followingCount = 9,
            ),
            unreadNotificationCount = 2,
            cartItemCount = 3,
        )
        repository.storedProfiles.value = profile
        repository.profileFailure = IllegalStateException("Profile must remain local")
        ProfilePresenter(repository = repository, navigator = FakeNavigator(ProfileScreen)).test(LocalLifecycleOwner provides resumedLifecycleOwner()) {
            var state = awaitItem()
            while (state.data == null) state = awaitItem()
            assertEquals(profile, state.data)
            assertFalse(state.isLoadingProfile)
            repository.storedProfiles.value = profile.copy(user = profile.user.copy(user = repository.user.copy(name = "Edited locally")))
            var updated = awaitItem()
            while (updated.data?.user?.user?.name != "Edited locally") updated = awaitItem()
            assertEquals(27L, updated.data.user.followersCount)
            assertEquals(0, repository.getCalls)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
