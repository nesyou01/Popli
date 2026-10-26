package com.nesyou.popli.data.auction.repositories

import com.nesyou.popli.data.auction.mappers.toDomain
import com.nesyou.popli.data.auction.requests.DiscussionReportRequest
import com.nesyou.popli.data.auction.requests.DiscussionRequest
import com.nesyou.popli.data.auction.responses.AuctionResultResponse
import com.nesyou.popli.data.auction.responses.ProductQuestionResponse
import com.nesyou.popli.data.auction.responses.ProductReplyResponse
import com.nesyou.popli.data.auction.responses.QuestionResultResponse
import com.nesyou.popli.data.auction.responses.ReplyResultResponse
import com.nesyou.popli.data.core.AppDispatchers
import com.nesyou.popli.data.core.auth.AuthDataSource
import com.nesyou.popli.data.core.mappers.toDomain
import com.nesyou.popli.data.core.responses.Api
import com.nesyou.popli.data.core.responses.PageResponse
import com.nesyou.popli.domain.auction.models.AuctionDetails
import com.nesyou.popli.domain.auction.models.DiscussionReportReason
import com.nesyou.popli.domain.auction.models.ProductQuestion
import com.nesyou.popli.domain.auction.models.ProductReply
import com.nesyou.popli.domain.auction.repositories.AuctionRepository
import com.nesyou.popli.domain.models.Page
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.parameter
import io.ktor.client.request.request
import io.ktor.client.request.setBody
import io.ktor.http.HttpMethod
import kotlinx.coroutines.withContext
import me.tatarka.inject.annotations.Inject

@Inject
class AuctionRepositoryImpl(
    private val httpClient: HttpClient,
    private val appDispatchers: AppDispatchers,
    private val authDataSource: AuthDataSource,
) : AuctionRepository {

    override suspend fun getAuction(auctionId: Long): AuctionDetails =
        withContext(appDispatchers.io) {
            api<AuctionResultResponse>(
                path = "auctions/$auctionId",
                method = HttpMethod.Get,
            ).auction.toDomain()
        }

    override suspend fun setFavorite(auctionId: Long, isFavorite: Boolean) =
        withContext(appDispatchers.io) {
            emptyRequest(
                path = "listings/$auctionId/favorite",
                method = if (isFavorite) HttpMethod.Put else HttpMethod.Delete,
            )
        }

    override suspend fun recordView(auctionId: Long) = withContext(appDispatchers.io) {
        emptyRequest(path = "listings/$auctionId/views", method = HttpMethod.Post)
    }

    override suspend fun getQuestions(
        productId: Long,
        page: Int,
        perPage: Int,
    ): Page<ProductQuestion> = withContext(appDispatchers.io) {
        httpClient.request("products/$productId/questions") {
            method = HttpMethod.Get
            authDataSource.addAuthorization(this)
            pagination(page = page, perPage = perPage)
        }.body<PageResponse<ProductQuestionResponse>>().toDomain(ProductQuestionResponse::toDomain)
    }

    override suspend fun addQuestion(productId: Long, body: String): ProductQuestion =
        withContext(appDispatchers.io) {
            validateBody(body)
            api<QuestionResultResponse>(
                path = "products/$productId/questions",
                method = HttpMethod.Post,
            ) {
                setBody(DiscussionRequest(body = body))
            }.question.toDomain()
        }

    override suspend fun deleteQuestion(productId: Long, questionId: Long) =
        withContext(appDispatchers.io) {
            emptyRequest(
                path = "products/$productId/questions/$questionId",
                method = HttpMethod.Delete,
            )
        }

    override suspend fun reportQuestion(
        productId: Long,
        questionId: Long,
        reason: DiscussionReportReason,
        details: String?,
    ) = withContext(appDispatchers.io) {
        report(
            path = "products/$productId/questions/$questionId/reports",
            reason = reason,
            details = details,
        )
    }

    override suspend fun getReplies(
        productId: Long,
        questionId: Long,
        page: Int,
        perPage: Int,
    ): Page<ProductReply> = withContext(appDispatchers.io) {
        httpClient.request("products/$productId/questions/$questionId/replies") {
            method = HttpMethod.Get
            authDataSource.addAuthorization(this)
            pagination(page = page, perPage = perPage)
        }.body<PageResponse<ProductReplyResponse>>().toDomain(ProductReplyResponse::toDomain)
    }

    override suspend fun addReply(
        productId: Long,
        questionId: Long,
        body: String,
    ): ProductReply = withContext(appDispatchers.io) {
        validateBody(body)
        api<ReplyResultResponse>(
            path = "products/$productId/questions/$questionId/replies",
            method = HttpMethod.Post,
        ) {
            setBody(DiscussionRequest(body = body))
        }.reply.toDomain()
    }

    override suspend fun deleteReply(productId: Long, questionId: Long, replyId: Long) =
        withContext(appDispatchers.io) {
            emptyRequest(
                path = "products/$productId/questions/$questionId/replies/$replyId",
                method = HttpMethod.Delete,
            )
        }

    override suspend fun reportReply(
        productId: Long,
        questionId: Long,
        replyId: Long,
        reason: DiscussionReportReason,
        details: String?,
    ) = withContext(appDispatchers.io) {
        report(
            path = "products/$productId/questions/$questionId/replies/$replyId/reports",
            reason = reason,
            details = details,
        )
    }

    private suspend fun report(path: String, reason: DiscussionReportReason, details: String?) {
        require(details == null || details.length <= 2000)
        emptyRequest(path = path, method = HttpMethod.Post) {
            setBody(DiscussionReportRequest(reason = reason.value, details = details))
        }
    }

    private fun validateBody(body: String) {
        require(body.isNotBlank() && body.length <= 1000)
    }

    private fun HttpRequestBuilder.pagination(page: Int, perPage: Int) {
        require(page >= 1 && perPage in 1..30)
        parameter(key = "page", value = page)
        parameter(key = "per_page", value = perPage)
    }

    private suspend inline fun <reified T> api(
        path: String,
        method: HttpMethod,
        block: HttpRequestBuilder.() -> Unit = {},
    ): T {
        val response = httpClient.request(path) {
            this.method = method
            authDataSource.addAuthorization(this)
            block()
        }.body<Api<T>>()
        return requireNotNull(response.data)
    }

    private suspend fun emptyRequest(
        path: String,
        method: HttpMethod,
        block: HttpRequestBuilder.() -> Unit = {},
    ) {
        httpClient.request(path) {
            this.method = method
            authDataSource.addAuthorization(this)
            block()
        }.body<Api<Unit>>()
    }
}
