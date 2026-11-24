package com.nesyou.popli.ui.profile

import com.nesyou.popli.domain.user.models.Profile
import com.nesyou.popli.domain.user.repositories.ProfileRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow

internal open class FakeProfileRepository : ProfileRepository {
    var profile = Profile(id = "01KBEXAMPLE2M3N4P5Q6R7STVW", name = "Actual Buyer", username = "actual_buyer", phoneNumber = "+212612345678", bio = "Keep my biography", avatarUrl = "https://example.com/avatar.jpg")
    private val storedProfiles = MutableStateFlow<Profile?>(profile)
    var storedProfile: Profile?
        get() = storedProfiles.value
        set(value) { storedProfiles.value = value }
    var storedSubscriptions = 0
    var storedReads = 0
    var storedFailure: Exception? = null
    var refreshedProfile: Profile? = null
    var profileFailure: Exception? = null
    var beforeGet: suspend () -> Unit = {}
    var getCalls = 0
    var failure: Exception? = null
    override fun observeStoredProfile(): Flow<Profile?> = flow {
        storedSubscriptions++
        storedFailure?.let { throw it }
        emitAll(storedProfiles)
    }

    override suspend fun getStoredProfile(): Profile? {
        storedReads++
        storedFailure?.let { throw it }
        return storedProfile
    }

    override suspend fun getProfile(): Profile {
        getCalls++
        beforeGet()
        failure?.let { throw it }
        profileFailure?.let { throw it }
        profile = refreshedProfile ?: profile
        storedProfile = profile
        return profile
    }

    override suspend fun getListings(page: Int, perPage: Int) = error("Unused")
    override suspend fun getBids(page: Int, perPage: Int, filter: com.nesyou.popli.domain.user.models.BidsFilter) = error("Unused")
    override suspend fun getSoldListings(page: Int, perPage: Int) = error("Unused")
    override suspend fun getReviews(sellerId: String, page: Int, perPage: Int) = error("Unused")
    override suspend fun getReviewsSummary(sellerId: String) = error("Unused")
    override suspend fun createReview(orderId: String, rating: Int, comment: String?) = error("Unused")
    override suspend fun getReviewsForModeration(page: Int, perPage: Int, filter: com.nesyou.popli.domain.user.models.MyReviewsFilter) = error("Unused")
    override suspend fun deleteReviewForModeration(reviewId: String) = error("Unused")
    override suspend fun getMyReviews(page: Int, perPage: Int, filter: com.nesyou.popli.domain.user.models.MyReviewsFilter) = error("Unused")
    override suspend fun getMyReviewsSummary() = error("Unused")
    override suspend fun updateMyReview(reviewId: String, rating: Int, comment: String?) = error("Unused")
    override suspend fun deleteMyReview(reviewId: String) = error("Unused")
    override suspend fun getFollowers(page: Int, perPage: Int) = error("Unused")
    override suspend fun getFollowing(page: Int, perPage: Int) = error("Unused")
}
