package com.nesyou.popli.data.user.repositories.impl

import com.nesyou.popli.data.core.AppDispatchers
import com.nesyou.popli.data.core.responses.Api
import com.nesyou.popli.data.user.mappers.toDomain
import com.nesyou.popli.data.user.responses.ProfileResponse
import com.nesyou.popli.data.user.session.AuthSessionManager
import com.nesyou.popli.domain.user.models.Profile
import com.nesyou.popli.domain.user.repositories.EditProfileRepository
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.patch
import io.ktor.client.request.setBody
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import me.tatarka.inject.annotations.Inject

@Inject
class EditProfileRepositoryImpl(
    private val httpClient: HttpClient,
    private val appDispatchers: AppDispatchers,
    private val authSessionManager: AuthSessionManager
) : EditProfileRepository {
    override suspend fun updateProfile(name: String?, username: String?, email: String?): Profile =
        patchProfile(buildJsonObject {
            name?.let { put("name", it) }
            username?.let { put("username", it) }
            email?.let { put("email", it) }
        })

    override suspend fun updateProfile(
        phoneNumber: String?,
        bio: String?,
        name: String?,
        username: String?,
        email: String?,
    ): Profile = patchProfile(buildJsonObject {
        put("phoneNumber", phoneNumber)
        put("bio", bio)
        name?.let { put("name", it) }
        username?.let { put("username", it) }
        email?.let { put("email", it) }
    })

    private suspend fun patchProfile(fields: JsonObject): Profile = withContext(appDispatchers.io) {
        val response = httpClient.patch("profile") {
            setBody(fields)
        }.body<Api<ProfileResponse>>()
        val profile = requireNotNull(response.data)

        authSessionManager.updateProfile(profile)

        profile.toDomain()
    }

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
