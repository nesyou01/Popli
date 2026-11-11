package com.nesyou.popli.ui.profile.edit

import com.nesyou.popli.domain.user.models.User
import com.nesyou.popli.domain.user.repositories.EditProfileRepository
import com.nesyou.popli.ui.profile.FakeProfileRepository

internal class FakeEditProfileRepository : FakeProfileRepository(), EditProfileRepository {
    var updateCalls = 0
    var beforeUpdate: suspend () -> Unit = {}
    var passwordArguments: List<String>? = null
    var avatar: Triple<ByteArray, String, String>? = null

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
