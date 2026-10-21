package com.nesyou.popli.data.user.repositories.impl

import com.nesyou.popli.data.core.AppDispatchers
import com.nesyou.popli.data.core.auth.AuthDataSource
import com.nesyou.popli.data.core.mappers.toDomain
import com.nesyou.popli.data.core.responses.Api
import com.nesyou.popli.data.core.responses.PageResponse
import com.nesyou.popli.data.user.local.UserSessionDataSource
import com.nesyou.popli.data.user.mappers.toDomain
import com.nesyou.popli.data.user.mappers.toUserResponse
import com.nesyou.popli.data.user.requests.ChangePasswordRequest
import com.nesyou.popli.data.user.requests.UpdateProfileRequest
import com.nesyou.popli.data.user.responses.CollectionResponse
import com.nesyou.popli.data.user.responses.ProfileListingResponse
import com.nesyou.popli.data.user.responses.ProfileOverviewResponse
import com.nesyou.popli.data.user.responses.PublicUserResponse
import com.nesyou.popli.data.user.responses.ReviewResponse
import com.nesyou.popli.data.user.responses.UpdatedUserResponse
import com.nesyou.popli.data.user.responses.UserResponse
import com.nesyou.popli.domain.models.ImmutableList
import com.nesyou.popli.domain.models.Page
import com.nesyou.popli.domain.user.models.ProfileListing
import com.nesyou.popli.domain.user.models.ProfileOverview
import com.nesyou.popli.domain.user.models.PublicUser
import com.nesyou.popli.domain.user.models.Review
import com.nesyou.popli.domain.user.models.User
import com.nesyou.popli.domain.user.repositories.ProfileRepository
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.forms.MultiPartFormDataContent
import io.ktor.client.request.forms.formData
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.request
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.contentType
import kotlinx.coroutines.withContext
import me.tatarka.inject.annotations.Inject

@Inject
class ProfileRepositoryImpl(
    private val httpClient: HttpClient,
    private val appDispatchers: AppDispatchers,
    private val authDataSource: AuthDataSource,
    private val userSessionDataSource: UserSessionDataSource,
) : ProfileRepository {

    override suspend fun getProfile(): ProfileOverview =
        withContext(appDispatchers.io) {
            val response = httpClient.get("profile") {
                authDataSource.addAuthorization(this)
            }.body<Api<ProfileOverviewResponse>>()

            val data = requireNotNull(response.data)

            userSessionDataSource.updateData { it.copy(user = data.user.toUserResponse()) }
            data.toDomain()
        }

    override suspend fun getListings(page: Int, perPage: Int): Page<ProfileListing> =
        withContext(appDispatchers.io) {
            val response = getCollection<PageResponse<ProfileListingResponse>>(
                path = "profile/listings",
                page = page,
                perPage = perPage,
            )
            response.toDomain(ProfileListingResponse::toDomain)
        }

    override suspend fun getFavorites(page: Int, perPage: Int): Page<ProfileListing> =
        withContext(appDispatchers.io) {
            val response = getCollection<PageResponse<ProfileListingResponse>>(
                path = "profile/favorites",
                page = page,
                perPage = perPage,
            )
            response.toDomain(ProfileListingResponse::toDomain)
        }

    override suspend fun getBids(page: Int, perPage: Int): Page<ProfileListing> =
        withContext(appDispatchers.io) {
            val response = getCollection<PageResponse<ProfileListingResponse>>(
                path = "profile/bids",
                page = page,
                perPage = perPage,
            )
            response.toDomain(ProfileListingResponse::toDomain)
        }

    override suspend fun getSoldListings(page: Int, perPage: Int): Page<ProfileListing> =
        withContext(appDispatchers.io) {
            val response = getCollection<PageResponse<ProfileListingResponse>>(
                path = "profile/sold",
                page = page,
                perPage = perPage,
            )
            response.toDomain(ProfileListingResponse::toDomain)
        }

    override suspend fun getReviews(page: Int, perPage: Int): ImmutableList<Review> =
        withContext(appDispatchers.io) {
            val response = getCollection<CollectionResponse<ReviewResponse>>(
                path = "profile/reviews",
                page = page,
                perPage = perPage,
            )
            ImmutableList(response.data.map { it.toDomain() })
        }

    override suspend fun getFollowers(page: Int, perPage: Int): ImmutableList<PublicUser> =
        withContext(appDispatchers.io) {
            val response = getCollection<CollectionResponse<PublicUserResponse>>(
                path = "profile/followers",
                page = page,
                perPage = perPage,
            )
            ImmutableList(response.data.map { it.toDomain() })
        }

    override suspend fun getFollowing(page: Int, perPage: Int): ImmutableList<PublicUser> =
        withContext(appDispatchers.io) {
            val response = getCollection<CollectionResponse<PublicUserResponse>>(
                path = "profile/following",
                page = page,
                perPage = perPage,
            )
            ImmutableList(response.data.map { it.toDomain() })
        }

    override suspend fun setFavorite(listingId: Long, isFavorite: Boolean) {
        withContext(appDispatchers.io) {
            httpClient.request("listings/$listingId/favorite") {
                method = if (isFavorite) HttpMethod.Put else HttpMethod.Delete
                authDataSource.addAuthorization(this)
            }.body<Api<Unit>>()
        }
    }

    override suspend fun updateProfile(name: String?, username: String?, email: String?): User =
        withContext(appDispatchers.io) {
            val response = httpClient.put("profile") {
                authDataSource.addAuthorization(this)
                setBody(UpdateProfileRequest(name = name, username = username, email = email))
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
                authDataSource.addAuthorization(this)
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
                authDataSource.addAuthorization(this)
                val multipart = MultiPartFormDataContent(formData {
                    append("avatar", bytes, Headers.build {
                        append(HttpHeaders.ContentType, ContentType.parse(contentType).toString())
                        append(HttpHeaders.ContentDisposition, "filename=\"$fileName\"")
                    })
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

    private suspend inline fun <reified T> getCollection(path: String, page: Int, perPage: Int): T {
        require(page >= 1)
        require(perPage in 1..50)
        return httpClient.get(path) {
            authDataSource.addAuthorization(this)
            parameter(key = "page", value = page)
            parameter(key = "per_page", value = perPage)
        }.body()
    }
}

