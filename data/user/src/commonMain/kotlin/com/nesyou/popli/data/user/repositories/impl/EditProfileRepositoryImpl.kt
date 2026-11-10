package com.nesyou.popli.data.user.repositories.impl

import com.nesyou.popli.data.core.AppDispatchers
import com.nesyou.popli.data.core.responses.Api
import com.nesyou.popli.data.core.utils.getBody
import com.nesyou.popli.data.user.local.UserSessionDataSource
import com.nesyou.popli.data.user.mappers.toDomain
import com.nesyou.popli.data.user.mappers.toUserResponse
import com.nesyou.popli.data.user.requests.ChangePasswordRequest
import com.nesyou.popli.data.user.requests.UpdateProfileRequest
import com.nesyou.popli.data.user.responses.ProfileOverviewResponse
import com.nesyou.popli.data.user.responses.UpdatedUserResponse
import com.nesyou.popli.data.user.responses.UserResponse
import com.nesyou.popli.domain.user.models.ProfileOverview
import com.nesyou.popli.domain.user.models.User
import com.nesyou.popli.domain.user.repositories.EditProfileRepository
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.forms.MultiPartFormDataContent
import io.ktor.client.request.forms.formData
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.encodeToJsonElement
import kotlinx.serialization.json.jsonObject
import me.tatarka.inject.annotations.Inject

@Inject
class EditProfileRepositoryImpl(
    private val httpClient: HttpClient,
    private val appDispatchers: AppDispatchers,
    private val userSessionDataSource: UserSessionDataSource,
) : EditProfileRepository {

    override fun observeStoredUser(): Flow<User?> = userSessionDataSource.data
        .map { it.user?.toDomain() }
        .distinctUntilChanged()

    override suspend fun getStoredUser(): User? = withContext(appDispatchers.io) {
        observeStoredUser().first()
    }

    override suspend fun getProfile(): ProfileOverview =
        withContext(appDispatchers.io) {
            val response = httpClient.getBody<Api<ProfileOverviewResponse>>("profile")

            val data = requireNotNull(response.data)

            userSessionDataSource.updateData { it.copy(user = data.user.toUserResponse()) }

            data.toDomain()
        }

    override suspend fun updateProfile(name: String?, username: String?, email: String?): User =
        withContext(appDispatchers.io) {
            val response = httpClient.put("profile") {
                setBody(UpdateProfileRequest(name = name, username = username, email = email))
            }.body<Api<UpdatedUserResponse>>()
            saveUser(requireNotNull(response.data).user)
        }

    override suspend fun updateProfile(
        phoneNumber: String?,
        bio: String?,
        name: String?,
        username: String?,
        email: String?,
    ): User = withContext(appDispatchers.io) {
        val request = UpdateProfileRequest(name = name, username = username, email = email)
        val fields = Json.encodeToJsonElement(request).jsonObject + mapOf(
            "phone_number" to (phoneNumber?.let(::JsonPrimitive) ?: JsonNull),
            "bio" to (bio?.let(::JsonPrimitive) ?: JsonNull),
        )
        val response = httpClient.put("profile") {
            contentType(ContentType.Application.Json)
            setBody(JsonObject(fields).toString())
        }.body<Api<UpdatedUserResponse>>()
        saveUser(requireNotNull(response.data).user)
    }

    override suspend fun updatePassword(
        currentPassword: String,
        password: String,
        passwordConfirmation: String,
    ) {
        withContext(appDispatchers.io) {
            httpClient.put("profile/password") {
                setBody(
                    ChangePasswordRequest(
                        currentPassword = currentPassword,
                        newPassword = password,
                        passwordConfirmation = passwordConfirmation,
                    )
                )
            }.body<Api<Unit>>()
        }
    }

    override suspend fun uploadAvatar(
        bytes: ByteArray,
        fileName: String,
        contentType: String
    ): User =
        withContext(appDispatchers.io) {
            require(bytes.isNotEmpty() && bytes.size <= 2048 * 1024)
            require(fileName.isNotBlank() && fileName.none { it == '"' || it == '\r' || it == '\n' })
            val response = httpClient.post("profile/avatar") {
                val multipart = MultiPartFormDataContent(formData {
                    append("avatar", bytes, Headers.build {
                        append(HttpHeaders.ContentType, ContentType.parse(contentType).toString())
                        append(HttpHeaders.ContentDisposition, "filename=\"$fileName\"")
                    }
                    )
                })
                contentType(multipart.contentType)
                setBody(multipart)
            }.body<Api<UpdatedUserResponse>>()
            saveUser(requireNotNull(response.data).user)
        }

    private suspend fun saveUser(response: UserResponse): User {
        userSessionDataSource.updateData { it.copy(user = response) }
        return response.toDomain()
    }

}
