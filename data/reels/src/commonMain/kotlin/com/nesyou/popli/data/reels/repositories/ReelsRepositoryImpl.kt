package com.nesyou.popli.data.reels.repositories

import com.nesyou.popli.data.core.AppDispatchers
import com.nesyou.popli.data.core.auth.AuthDataSource
import com.nesyou.popli.data.core.responses.Api
import com.nesyou.popli.data.reels.mappers.toDomain
import com.nesyou.popli.data.reels.requests.ReelCommentRequest
import com.nesyou.popli.data.reels.requests.ReelReportRequest
import com.nesyou.popli.data.reels.requests.UpdateReelRequest
import com.nesyou.popli.data.reels.responses.ReelCommentResultResponse
import com.nesyou.popli.data.reels.responses.ReelCommentsResponse
import com.nesyou.popli.data.reels.responses.ReelFeedResponse
import com.nesyou.popli.data.reels.responses.ReelLikeResponse
import com.nesyou.popli.data.reels.responses.ReelResultResponse
import com.nesyou.popli.data.reels.responses.ReelShareResponse
import com.nesyou.popli.domain.models.CursorPage
import com.nesyou.popli.domain.models.ImmutableList
import com.nesyou.popli.domain.reels.models.Reel
import com.nesyou.popli.domain.reels.models.ReelComment
import com.nesyou.popli.domain.reels.models.ReelDetails
import com.nesyou.popli.domain.reels.models.ReelFeed
import com.nesyou.popli.domain.reels.models.ReelLike
import com.nesyou.popli.domain.reels.models.ReelReportReason
import com.nesyou.popli.domain.reels.models.ReelShare
import com.nesyou.popli.domain.reels.repositories.ReelsRepository
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.forms.MultiPartFormDataContent
import io.ktor.client.request.forms.formData
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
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
class ReelsRepositoryImpl(
    private val httpClient: HttpClient,
    private val appDispatchers: AppDispatchers,
    private val authDataSource: AuthDataSource,
) : ReelsRepository {

    override suspend fun getFeed(cursor: String?): ReelFeed =
        withContext(appDispatchers.io) {
            val response = httpClient.get("reels") {
                authDataSource.addAuthorization(this)
                pagination(cursor = cursor)
            }.body<ReelFeedResponse>()

            ReelFeed(
                data = ImmutableList(response.data.map { it.toDomain() }),
                unreadNotificationCount = response.meta.unreadNotificationCount,
                cartItemCount = response.meta.cartItemCount,
                serverTime = response.meta.serverTime,
                nextCursor = response.meta.nextCursor,
                previousCursor = response.meta.previousCursor,
            )
        }

    override suspend fun getReel(reelId: Long): ReelDetails =
        withContext(appDispatchers.io) {
            val response = api<ReelResultResponse>(path = "reels/$reelId", method = HttpMethod.Get)
            ReelDetails(reel = response.reel.toDomain(), serverTime = response.serverTime)
        }

    override suspend fun uploadReel(
        auctionId: Long,
        bytes: ByteArray,
        fileName: String,
        contentType: String,
        caption: String?,
        hashtags: List<String>,
    ): Reel = withContext(appDispatchers.io) {
        require(bytes.isNotEmpty() && bytes.size <= 102400 * 1024)
        require(fileName.isNotBlank() && fileName.none { it == '"' || it == '\r' || it == '\n' })

        val multipart = MultiPartFormDataContent(formData {
            append("auction_id", auctionId.toString())
            caption?.let { append("caption", it) }
            hashtags.forEach { append("hashtags[]", it) }
            append("video", bytes, Headers.build {
                append(HttpHeaders.ContentType, ContentType.parse(contentType).toString())
                append(HttpHeaders.ContentDisposition, "filename=\"$fileName\"")
            })
        })
        val response = httpClient.post("reels") {
            authDataSource.addAuthorization(this)
            contentType(multipart.contentType)
            setBody(multipart)
        }.body<Api<ReelResultResponse>>()
        requireNotNull(response.data).reel.toDomain()
    }

    override suspend fun updateReel(
        reelId: Long,
        auctionId: Long?,
        caption: String?,
        hashtags: List<String>?,
    ): Reel =
        withContext(appDispatchers.io) {
            api<ReelResultResponse>(path = "reels/$reelId", method = HttpMethod.Put) {
                setBody(
                    UpdateReelRequest(
                        auctionId = auctionId,
                        caption = caption,
                        hashtags = hashtags
                    )
                )
            }.reel.toDomain()
        }

    override suspend fun deleteReel(reelId: Long) = withContext(appDispatchers.io) {
        emptyRequest(path = "reels/$reelId", method = HttpMethod.Delete)
    }

    override suspend fun setLiked(reelId: Long, isLiked: Boolean): ReelLike =
        withContext(appDispatchers.io) {
            val result = api<ReelLikeResponse>(
                path = "reels/$reelId/like",
                method = if (isLiked) HttpMethod.Put else HttpMethod.Delete,
            )
            ReelLike(likeCount = result.likeCount, isLiked = result.isLiked)
        }

    override suspend fun getComments(
        reelId: Long,
        cursor: String?,
    ): CursorPage<ReelComment> =
        withContext(appDispatchers.io) {
            val result = httpClient.get("reels/$reelId/comments") {
                authDataSource.addAuthorization(this)
                pagination(cursor = cursor)
            }.body<ReelCommentsResponse>()
            CursorPage(
                data = ImmutableList(result.data.map { it.toDomain() }),
                nextCursor = result.meta.nextCursor,
                previousCursor = result.meta.previousCursor,
            )
        }

    override suspend fun addComment(
        reelId: Long,
        body: String,
    ): ReelComment = withContext(appDispatchers.io) {
        api<ReelCommentResultResponse>(path = "reels/$reelId/comments", method = HttpMethod.Post) {
            setBody(ReelCommentRequest(body))
        }.comment.toDomain()
    }

    override suspend fun deleteComment(reelId: Long, commentId: Long) =
        withContext(appDispatchers.io) {
            emptyRequest(path = "reels/$reelId/comments/$commentId", method = HttpMethod.Delete)
        }

    override suspend fun reportReel(
        reelId: Long,
        reason: ReelReportReason,
        details: String?,
    ) = withContext(appDispatchers.io) {
        emptyRequest(path = "reels/$reelId/reports", method = HttpMethod.Post) {
            setBody(ReelReportRequest(reason = reason.name.lowercase(), details = details))
        }
    }

    override suspend fun recordView(reelId: Long) = withContext(appDispatchers.io) {
        emptyRequest(path = "reels/$reelId/views", method = HttpMethod.Post)
    }

    override suspend fun recordShare(reelId: Long): ReelShare = withContext(appDispatchers.io) {
        val result = api<ReelShareResponse>(path = "reels/$reelId/shares", method = HttpMethod.Post)
        ReelShare(reelId = result.reelId, shareCount = result.shareCount)
    }

    private fun HttpRequestBuilder.pagination(cursor: String?) {
        require(cursor == null || cursor.length <= 2048)
        cursor?.let { parameter(key = "cursor", value = it) }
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
