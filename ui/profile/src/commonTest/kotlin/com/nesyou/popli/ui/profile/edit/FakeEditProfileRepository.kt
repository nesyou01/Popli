package com.nesyou.popli.ui.profile.edit

import com.nesyou.popli.domain.user.models.Profile
import com.nesyou.popli.domain.user.models.ProfileOverview
import com.nesyou.popli.domain.user.models.User
import com.nesyou.popli.domain.user.repositories.EditProfileRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow

internal class FakeEditProfileRepository : EditProfileRepository {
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
    var updateCalls = 0
    var failure: Exception? = null
    var beforeUpdate: suspend () -> Unit = {}
    var passwordArguments: List<String>? = null
    var avatar: Triple<ByteArray, String, String>? = null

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

    override suspend fun updateProfile(name: String?, username: String?, email: String?): User {
        updateCalls++
        beforeUpdate()
        failure?.let { throw it }
        user = user.copy(name = name ?: user.name, username = username ?: user.username, email = email ?: user.email)
        storedUser = user
        return user
    }

    override suspend fun updateProfile(phoneNumber: String?, bio: String?, name: String?, username: String?, email: String?): User {
        updateCalls++
        beforeUpdate()
        failure?.let { throw it }
        user = user.copy(phoneNumber = phoneNumber, bio = bio, name = name ?: user.name, username = username ?: user.username, email = email ?: user.email)
        storedUser = user
        return user
    }

    override suspend fun updatePassword(currentPassword: String, password: String, passwordConfirmation: String) {
        updateCalls++
        beforeUpdate()
        failure?.let { throw it }
        passwordArguments = listOf(currentPassword, password, passwordConfirmation)
    }

    override suspend fun uploadAvatar(bytes: ByteArray, fileName: String, contentType: String): User {
        updateCalls++
        beforeUpdate()
        failure?.let { throw it }
        avatar = Triple(bytes, fileName, contentType)
        user = user.copy(avatarUrl = "https://example.com/new-avatar.jpg")
        storedUser = user
        return user
    }
}
