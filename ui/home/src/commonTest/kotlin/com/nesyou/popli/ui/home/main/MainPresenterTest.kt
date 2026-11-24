package com.nesyou.popli.ui.home.main

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.nesyou.popli.domain.user.models.BidsFilter
import com.nesyou.popli.domain.user.models.MyReviewsFilter
import com.nesyou.popli.domain.user.models.Profile
import com.nesyou.popli.domain.user.repositories.ProfileRepository
import com.nesyou.popli.ui.navigation.MainScreen
import com.slack.circuit.test.FakeNavigator
import com.slack.circuit.test.test
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class MainPresenterTest {
    @Test
    fun refreshesCurrentUserOnceWhenLoginUserBecomesAvailable() = runTest {
        Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
        try {
            val repository = LoginProfileRepository()
            val lifecycleOwner = object : LifecycleOwner {
                override val lifecycle = LifecycleRegistry.createUnsafe(this).apply {
                    currentState = Lifecycle.State.RESUMED
                }
            }
            MainPresenter(
                navigator = FakeNavigator(MainScreen),
                profileRepository = repository,
            ).test(LocalLifecycleOwner provides lifecycleOwner) {
                awaitItem()
                runCurrent()
                assertEquals(0, repository.profileRequests)
                repository.profiles.value = Profile(id = "buyer-id", name = "Buyer")
                runCurrent()
                assertEquals(1, repository.profileRequests)
                repository.profiles.value = Profile(id = "buyer-id", name = "Edited Buyer")
                runCurrent()
                assertEquals(1, repository.profileRequests)
                cancelAndIgnoreRemainingEvents()
            }
        } finally {
            Dispatchers.resetMain()
        }
    }
}

private class LoginProfileRepository : ProfileRepository {
    val profiles = MutableStateFlow<Profile?>(null)
    var profileRequests = 0

    override fun observeStoredProfile() = profiles
    override suspend fun getStoredProfile() = profiles.value
    override suspend fun getProfile(): Profile {
        profileRequests++
        error("Offline")
    }

    override suspend fun getListings(page: Int, perPage: Int) = error("Unused")
    override suspend fun getBids(page: Int, perPage: Int, filter: BidsFilter) = error("Unused")
    override suspend fun getSoldListings(page: Int, perPage: Int) = error("Unused")
    override suspend fun getReviews(sellerId: String, page: Int, perPage: Int) = error("Unused")
    override suspend fun getReviewsSummary(sellerId: String) = error("Unused")
    override suspend fun createReview(orderId: String, rating: Int, comment: String?) = error("Unused")
    override suspend fun getReviewsForModeration(page: Int, perPage: Int, filter: com.nesyou.popli.domain.user.models.MyReviewsFilter) = error("Unused")
    override suspend fun deleteReviewForModeration(reviewId: String) = error("Unused")
    override suspend fun getMyReviews(page: Int, perPage: Int, filter: MyReviewsFilter) = error("Unused")
    override suspend fun getMyReviewsSummary() = error("Unused")
    override suspend fun updateMyReview(reviewId: String, rating: Int, comment: String?) = error("Unused")
    override suspend fun deleteMyReview(reviewId: String) = error("Unused")
    override suspend fun getFollowers(page: Int, perPage: Int) = error("Unused")
    override suspend fun getFollowing(page: Int, perPage: Int) = error("Unused")
}
