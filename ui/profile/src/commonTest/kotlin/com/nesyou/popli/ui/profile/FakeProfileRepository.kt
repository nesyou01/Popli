package com.nesyou.popli.ui.profile

import com.nesyou.popli.domain.user.models.Profile
import com.nesyou.popli.domain.user.models.ProfileOverview
import com.nesyou.popli.domain.user.models.User
import com.nesyou.popli.domain.user.repositories.ProfileRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow

internal open class FakeProfileRepository : ProfileRepository {
    var user = User(id = 42, name = "Actual Buyer", username = "actual_buyer", phoneNumber = "+212612345678", bio = "Keep my biography", avatarUrl = "https://example.com/avatar.jpg")
    private val storedUsers = MutableStateFlow<User?>(user)
    var storedUser: User?
        get() = storedUsers.value
        set(value) { storedUsers.value = value }
    var storedSubscriptions = 0
    var storedReads = 0
    var storedFailure: Exception? = null
    var refreshedUser: User? = null
    var profileFailure: Exception? = null
    var beforeGet: suspend () -> Unit = {}
    var getCalls = 0
    var failure: Exception? = null
    val storedProfiles = MutableStateFlow<ProfileOverview?>(null)

    override fun observeStoredProfile(): Flow<ProfileOverview?> = storedProfiles

    override fun observeStoredUser(): Flow<User?> = flow {
        storedSubscriptions++
        storedFailure?.let { throw it }
        emitAll(storedUsers)
    }

    override suspend fun getStoredUser(): User? {
        storedReads++
        storedFailure?.let { throw it }
        return storedUser
    }

    override suspend fun getProfile(): ProfileOverview {
        getCalls++
        beforeGet()
        failure?.let { throw it }
        profileFailure?.let { throw it }
        user = refreshedUser ?: user
        storedUser = user
        return ProfileOverview(
            user = Profile(user = user, isVerified = false, isTopSeller = false, rating = null, reviewCount = 0, itemsForSaleCount = 0, itemsSoldCount = 0, followersCount = 0, followingCount = 0),
            unreadNotificationCount = 0,
            cartItemCount = 0,
        )
    }

    override suspend fun getListings(page: Int, perPage: Int) = error("Unused")
    override suspend fun getBids(page: Int, perPage: Int, filter: com.nesyou.popli.domain.user.models.BidsFilter) = error("Unused")
    override suspend fun getSoldListings(page: Int, perPage: Int) = error("Unused")
    override suspend fun getReviews(page: Int, perPage: Int) = error("Unused")
    override suspend fun getMyReviews(page: Int, perPage: Int, filter: com.nesyou.popli.domain.user.models.MyReviewsFilter) = error("Unused")
    override suspend fun getMyReviewsSummary() = error("Unused")
    override suspend fun updateMyReview(reviewId: Long, rating: Int, comment: String?) = error("Unused")
    override suspend fun deleteMyReview(reviewId: Long) = error("Unused")
    override suspend fun getFollowers(page: Int, perPage: Int) = error("Unused")
    override suspend fun getFollowing(page: Int, perPage: Int) = error("Unused")
}
