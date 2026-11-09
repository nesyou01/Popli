package com.nesyou.popli.data.user.repositories.impl

import com.nesyou.popli.data.catalog.responses.AuctionSummaryResponse
import com.nesyou.popli.data.core.AppDispatchers
import com.nesyou.popli.data.core.mappers.toDomain
import com.nesyou.popli.data.core.responses.Api
import com.nesyou.popli.data.core.responses.PageResponse
import com.nesyou.popli.data.core.responses.PublicUserResponse
import com.nesyou.popli.data.core.utils.getApiData
import com.nesyou.popli.data.core.utils.getBody
import com.nesyou.popli.data.user.local.UserSessionDataSource
import com.nesyou.popli.data.user.mappers.toDomain
import com.nesyou.popli.data.user.mappers.toUserResponse
import com.nesyou.popli.data.user.requests.ChangePasswordRequest
import com.nesyou.popli.data.user.requests.UpdateProfileRequest
import com.nesyou.popli.data.user.requests.UpdateReviewRequest
import com.nesyou.popli.data.user.responses.BidsResponse
import com.nesyou.popli.data.user.responses.CollectionResponse
import com.nesyou.popli.data.user.responses.MyReviewResponse
import com.nesyou.popli.data.user.responses.MyReviewsSummaryResponse
import com.nesyou.popli.data.user.responses.ProfileOverviewResponse
import com.nesyou.popli.data.user.responses.ReviewResponse
import com.nesyou.popli.data.user.responses.UpdatedMyReviewResponse
import com.nesyou.popli.data.user.responses.UpdatedUserResponse
import com.nesyou.popli.data.user.responses.UserResponse
import com.nesyou.popli.domain.models.ImmutableList
import com.nesyou.popli.domain.models.Page
import com.nesyou.popli.domain.user.models.BidsFilter
import com.nesyou.popli.domain.user.models.BidsPage
import com.nesyou.popli.domain.user.models.MyReview
import com.nesyou.popli.domain.user.models.MyReviewsFilter
import com.nesyou.popli.domain.user.models.MyReviewsSummary
import com.nesyou.popli.domain.user.models.ProfileListing
import com.nesyou.popli.domain.user.models.ProfileOverview
import com.nesyou.popli.domain.user.models.PublicUser
import com.nesyou.popli.domain.user.models.Review
import com.nesyou.popli.domain.user.models.User
import com.nesyou.popli.domain.user.repositories.ProfileRepository
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.forms.MultiPartFormDataContent
import io.ktor.client.request.forms.formData
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import me.tatarka.inject.annotations.Inject

@Inject
class ProfileRepositoryImpl(
    private val httpClient: HttpClient,
    private val appDispatchers: AppDispatchers,
    private val userSessionDataSource: UserSessionDataSource,
) : ProfileRepository {

    override suspend fun getProfile(): ProfileOverview =
        withContext(appDispatchers.io) {
            val response = httpClient.getBody<Api<ProfileOverviewResponse>>("profile")

            val data = requireNotNull(response.data)

            userSessionDataSource.updateData { it.copy(user = data.user.toUserResponse()) }
            data.toDomain()
        }

    override suspend fun getListings(page: Int, perPage: Int): Page<ProfileListing> =
        withContext(appDispatchers.io) {
            val response = getCollection<PageResponse<AuctionSummaryResponse>>(
                path = "profile/listings",
                page = page,
                perPage = perPage,
            )
            response.toDomain(AuctionSummaryResponse::toDomain)
        }

    override suspend fun getBids(page: Int, perPage: Int, filter: BidsFilter): BidsPage =
        withContext(appDispatchers.io) {
            require(page >= 1)
            require(perPage in 1..50)
            val response = httpClient.getApiData<BidsResponse>("profile/bids") {
                parameter(key = "page", value = page)
                parameter(key = "per_page", value = perPage)
                parameter(key = "status", value = filter.value)
            }
            response.toDomain()
        }

    override suspend fun getSoldListings(page: Int, perPage: Int): Page<ProfileListing> =
        withContext(appDispatchers.io) {
            val response = getCollection<PageResponse<AuctionSummaryResponse>>(
                path = "profile/sold",
                page = page,
                perPage = perPage,
            )
            response.toDomain(AuctionSummaryResponse::toDomain)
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

    override suspend fun getMyReviews(
        page: Int,
        perPage: Int,
        filter: MyReviewsFilter,
    ): Page<MyReview> = withContext(appDispatchers.io) {
        require(page >= 1)
        require(perPage in 1..50)
        val response = httpClient.getApiData<PageResponse<MyReviewResponse>>("profile/my-reviews") {
            parameter(key = "page", value = page)
            parameter(key = "per_page", value = perPage)
            parameter(key = "filter", value = filter.value)
        }
        response.toDomain(MyReviewResponse::toDomain)
    }

    override suspend fun getMyReviewsSummary(): MyReviewsSummary =
        withContext(appDispatchers.io) {
            httpClient.getApiData<MyReviewsSummaryResponse>("profile/my-reviews/summary").toDomain()
        }

    override suspend fun updateMyReview(reviewId: Long, rating: Int, comment: String?): MyReview =
        withContext(appDispatchers.io) {
            require(rating in 1..5)
            require(comment == null || comment.indices.count { index ->
                index == 0 || !comment[index].isLowSurrogate() || !comment[index - 1].isHighSurrogate()
            } <= 2000)
            val response = httpClient.put("profile/my-reviews/$reviewId") {
                contentType(ContentType.Application.Json)
                setBody(Json.encodeToString(UpdateReviewRequest(rating = rating, comment = comment)))
            }.body<Api<UpdatedMyReviewResponse>>()
            requireNotNull(response.data).review.toDomain()
        }

    override suspend fun deleteMyReview(reviewId: Long) {
        withContext(appDispatchers.io) {
            httpClient.delete("profile/my-reviews/$reviewId").body<Api<Unit>>()
        }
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

    override suspend fun updateProfile(name: String?, username: String?, email: String?): User =
        withContext(appDispatchers.io) {
            val response = httpClient.put("profile") {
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
        return httpClient.getApiData(path) {
            parameter(key = "page", value = page)
            parameter(key = "per_page", value = perPage)
        }
    }
}

