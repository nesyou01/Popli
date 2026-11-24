package com.nesyou.popli.data.user.repositories.impl

import com.nesyou.popli.data.catalog.responses.AuctionSummaryResponse
import com.nesyou.popli.data.core.AppDispatchers
import com.nesyou.popli.data.core.mappers.toDomain
import com.nesyou.popli.data.core.responses.Api
import com.nesyou.popli.data.core.responses.PageResponse
import com.nesyou.popli.data.core.responses.PublicUserResponse
import com.nesyou.popli.data.core.utils.getApiData
import com.nesyou.popli.data.user.local.UserSessionDataSource
import com.nesyou.popli.data.user.mappers.toDomain
import com.nesyou.popli.data.user.requests.UpdateReviewRequest
import com.nesyou.popli.data.user.responses.BidsResponse
import com.nesyou.popli.data.user.responses.CollectionResponse
import com.nesyou.popli.data.user.responses.MyReviewResponse
import com.nesyou.popli.data.user.responses.MyReviewsSummaryResponse
import com.nesyou.popli.data.user.responses.ProfileResponse
import com.nesyou.popli.data.user.responses.ReviewResponse
import com.nesyou.popli.domain.models.ImmutableList
import com.nesyou.popli.domain.models.Page
import com.nesyou.popli.domain.user.models.BidsFilter
import com.nesyou.popli.domain.user.models.BidsPage
import com.nesyou.popli.domain.user.models.MyReview
import com.nesyou.popli.domain.user.models.MyReviewsFilter
import com.nesyou.popli.domain.user.models.MyReviewsSummary
import com.nesyou.popli.domain.user.models.Profile
import com.nesyou.popli.domain.user.models.ProfileListing
import com.nesyou.popli.domain.user.models.PublicUser
import com.nesyou.popli.domain.user.models.Review
import com.nesyou.popli.domain.user.repositories.ProfileRepository
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import me.tatarka.inject.annotations.Inject

@Inject
class ProfileRepositoryImpl(
    private val httpClient: HttpClient,
    private val appDispatchers: AppDispatchers,
    private val userSessionDataSource: UserSessionDataSource,
) : ProfileRepository {

    override fun observeStoredProfile(): Flow<Profile?> = userSessionDataSource.data
        .map { session -> session.profile?.toDomain() }
        .distinctUntilChanged()

    override suspend fun getStoredProfile(): Profile? = withContext(appDispatchers.io) {
        observeStoredProfile().first()
    }

    override suspend fun getProfile(): Profile = withContext(appDispatchers.io) {
        val requestedSession = userSessionDataSource.data.first()
        val profile = httpClient.getApiData<ProfileResponse>("profile")
        userSessionDataSource.updateData { session ->
            if (session.sessionId == requestedSession.sessionId &&
                session.profile?.id == requestedSession.profile?.id &&
                !session.token.isNullOrBlank()
            ) {
                session.copy(profile = profile)
            } else {
                session
            }
        }
        profile.toDomain()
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

    override suspend fun getReviews(sellerId: String, page: Int, perPage: Int): Page<Review> =
        withContext(appDispatchers.io) {
            validateReviewPagination(page = page, perPage = perPage)
            httpClient.getApiData<ReviewResponse, Review>(
                urlString = "users/$sellerId/reviews",
                page = page,
                perPage = perPage,
                transform = ReviewResponse::toDomain,
            )
        }

    override suspend fun getReviewsSummary(sellerId: String): MyReviewsSummary =
        withContext(appDispatchers.io) {
            httpClient.getApiData<MyReviewsSummaryResponse>("users/$sellerId/reviews/summary").toDomain()
        }

    override suspend fun createReview(orderId: String, rating: Int, comment: String?): Review =
        withContext(appDispatchers.io) {
            validateReview(rating = rating, comment = comment)
            val response = httpClient.post("orders/$orderId/review") {
                contentType(ContentType.Application.Json)
                setBody(UpdateReviewRequest(rating = rating, comment = comment))
            }.body<Api<ReviewResponse>>()
            requireNotNull(response.data).toDomain()
        }

    override suspend fun getMyReviews(
        page: Int,
        perPage: Int,
        filter: MyReviewsFilter,
    ): Page<MyReview> = withContext(appDispatchers.io) {
        getReviewPage(path = "reviews/mine", page = page, perPage = perPage, filter = filter)
    }

    override suspend fun getReviewsForModeration(
        page: Int,
        perPage: Int,
        filter: MyReviewsFilter,
    ): Page<MyReview> = withContext(appDispatchers.io) {
        getReviewPage(path = "admin/reviews", page = page, perPage = perPage, filter = filter)
    }

    override suspend fun getMyReviewsSummary(): MyReviewsSummary =
        withContext(appDispatchers.io) {
            httpClient.getApiData<MyReviewsSummaryResponse>("reviews/mine/summary").toDomain()
        }

    override suspend fun updateMyReview(reviewId: String, rating: Int, comment: String?): MyReview =
        withContext(appDispatchers.io) {
            validateReview(rating = rating, comment = comment)
            val response = httpClient.put("reviews/$reviewId") {
                contentType(ContentType.Application.Json)
                setBody(UpdateReviewRequest(rating = rating, comment = comment))
            }.body<Api<MyReviewResponse>>()
            requireNotNull(response.data).toDomain()
        }

    override suspend fun deleteMyReview(reviewId: String) {
        withContext(appDispatchers.io) {
            httpClient.delete("reviews/$reviewId")
        }
    }

    override suspend fun deleteReviewForModeration(reviewId: String) {
        withContext(appDispatchers.io) {
            httpClient.delete("admin/reviews/$reviewId")
        }
    }

    private suspend fun getReviewPage(
        path: String,
        page: Int,
        perPage: Int,
        filter: MyReviewsFilter,
    ): Page<MyReview> {
        validateReviewPagination(page = page, perPage = perPage)
        return httpClient.getApiData<MyReviewResponse, MyReview>(
            urlString = path,
            page = page,
            perPage = perPage,
            transform = MyReviewResponse::toDomain,
        ) {
            parameter(key = "filter", value = filter.value)
        }
    }

    private fun validateReviewPagination(page: Int, perPage: Int) {
        require(page >= 1)
        require(perPage in 1..100)
    }

    private fun validateReview(rating: Int, comment: String?) {
        require(rating in 1..5)
        require(comment == null || comment.count { !it.isLowSurrogate() } <= 2000)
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

    private suspend inline fun <reified T> getCollection(path: String, page: Int, perPage: Int): T {
        require(page >= 1)
        require(perPage in 1..50)
        return httpClient.getApiData(path) {
            parameter(key = "page", value = page)
            parameter(key = "per_page", value = perPage)
        }
    }
}

