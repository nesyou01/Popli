package com.nesyou.popli.data.user.repositories.impl

import com.nesyou.popli.domain.user.models.Profile
import com.nesyou.popli.domain.user.repositories.EditProfileRepository
import me.tatarka.inject.annotations.Inject

@Inject
class EditProfileRepositoryImpl : EditProfileRepository {
    override suspend fun updateProfile(name: String?, username: String?, email: String?): Profile =
        throw UnsupportedOperationException("Profile editing is not supported by the current API")

    override suspend fun updateProfile(
        phoneNumber: String?,
        bio: String?,
        name: String?,
        username: String?,
        email: String?,
    ): Profile = throw UnsupportedOperationException("Profile editing is not supported by the current API")

    override suspend fun updatePassword(
        currentPassword: String,
        password: String,
        passwordConfirmation: String,
    ) {
        throw UnsupportedOperationException("Password changes are not supported by the current API")
    }

    override suspend fun uploadAvatar(
        bytes: ByteArray,
        fileName: String,
        contentType: String,
    ): Profile = throw UnsupportedOperationException("Avatar uploads are not supported by the current API")
}
