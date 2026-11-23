package com.nesyou.popli.ui.profile.edit

import com.nesyou.popli.domain.user.models.Profile
import com.nesyou.popli.domain.user.repositories.EditProfileRepository
import com.nesyou.popli.ui.profile.FakeProfileRepository

internal class FakeEditProfileRepository : FakeProfileRepository(), EditProfileRepository {
    var updateCalls = 0
    var beforeUpdate: suspend () -> Unit = {}
    var passwordArguments: List<String>? = null
    var avatar: Triple<ByteArray, String, String>? = null

    override suspend fun updateProfile(name: String?, username: String?, email: String?): Profile {
        updateCalls++
        beforeUpdate()
        failure?.let { throw it }
        profile = profile.copy(name = name ?: profile.name, username = username ?: profile.username, email = email ?: profile.email)
        storedProfile = profile
        return profile
    }

    override suspend fun updateProfile(phoneNumber: String?, bio: String?, name: String?, username: String?, email: String?): Profile {
        updateCalls++
        beforeUpdate()
        failure?.let { throw it }
        profile = profile.copy(phoneNumber = phoneNumber, bio = bio, name = name ?: profile.name, username = username ?: profile.username, email = email ?: profile.email)
        storedProfile = profile
        return profile
    }

    override suspend fun updatePassword(currentPassword: String, password: String, passwordConfirmation: String) {
        updateCalls++
        beforeUpdate()
        failure?.let { throw it }
        passwordArguments = listOf(currentPassword, password, passwordConfirmation)
    }

    override suspend fun uploadAvatar(bytes: ByteArray, fileName: String, contentType: String): Profile {
        updateCalls++
        beforeUpdate()
        failure?.let { throw it }
        avatar = Triple(bytes, fileName, contentType)
        profile = profile.copy(avatarUrl = "https://example.com/new-avatar.jpg")
        storedProfile = profile
        return profile
    }
}
