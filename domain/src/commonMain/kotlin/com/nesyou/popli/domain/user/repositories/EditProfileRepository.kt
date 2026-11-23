package com.nesyou.popli.domain.user.repositories

import com.nesyou.popli.domain.user.models.Profile

/** Profile editing operations, including nullable contact and biography fields. */
interface EditProfileRepository {
    suspend fun updateProfile(name: String? = null, username: String? = null, email: String? = null): Profile

    /**
     * Updates phone and biography together; null clears either field.
     * Null name, username, or email leaves that field unchanged.
     */
    suspend fun updateProfile(
        phoneNumber: String?,
        bio: String?,
        name: String? = null,
        username: String? = null,
        email: String? = null,
    ): Profile

    suspend fun updatePassword(currentPassword: String, password: String, passwordConfirmation: String)

    suspend fun uploadAvatar(bytes: ByteArray, fileName: String, contentType: String): Profile
}
