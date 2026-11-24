package com.nesyou.popli.ui.profile.me

import androidx.lifecycle.compose.LocalLifecycleOwner
import com.nesyou.popli.domain.user.repositories.AuthRepository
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

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class ProfilePresenterTest {
    @BeforeTest fun setUp() { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    @AfterTest fun tearDown() { Dispatchers.resetMain() }

    @Test
    fun displaysAndObservesLocalProfileWithoutFetching() = runTest {
        val repository = FakeProfileRepository()
        val profile = repository.profile.copy(isVerifiedSeller = true, isTopSeller = true, reviewCount = 7, averageRating = 4.6)
        repository.storedProfile = profile
        repository.profileFailure = IllegalStateException("Profile must remain local")
        ProfilePresenter(
            repository = repository,
            authRepository = object : AuthRepository {
                override suspend fun logout() = Unit
                override suspend fun login(id: String, password: String) = error("Unused")
                override suspend fun register(email: String, name: String, password: String, passwordConfirmation: String) = error("Unused")
            },
            navigator = FakeNavigator(ProfileScreen),
        ).test(LocalLifecycleOwner provides resumedLifecycleOwner()) {
            var state = awaitItem()
            while (state.profile == null) state = awaitItem()
            assertEquals(profile, state.profile)
            repository.storedProfile = profile.copy(name = "Edited locally")
            var updated = awaitItem()
            while (updated.profile?.name != "Edited locally") updated = awaitItem()
            assertEquals(true, updated.profile.isVerifiedSeller)
            assertEquals(true, updated.profile.isTopSeller)
            assertEquals(7L, updated.profile.reviewCount)
            assertEquals(4.6, updated.profile.averageRating)
            assertEquals(0, repository.getCalls)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
