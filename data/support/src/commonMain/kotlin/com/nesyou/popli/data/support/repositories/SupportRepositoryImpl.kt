package com.nesyou.popli.data.support.repositories

import com.nesyou.popli.data.core.AppDispatchers
import com.nesyou.popli.data.core.utils.getApiData
import com.nesyou.popli.data.support.mappers.toDetails
import com.nesyou.popli.data.support.mappers.toDomain
import com.nesyou.popli.data.support.responses.SupportArticleResponse
import com.nesyou.popli.data.support.responses.SupportHomeResponse
import com.nesyou.popli.data.support.responses.SupportTopicResponse
import com.nesyou.popli.domain.support.models.SupportArticle
import com.nesyou.popli.domain.support.models.SupportHome
import com.nesyou.popli.domain.support.models.SupportTopicDetails
import com.nesyou.popli.domain.support.repositories.SupportRepository
import io.ktor.client.HttpClient
import io.ktor.http.appendPathSegments
import kotlinx.coroutines.withContext
import me.tatarka.inject.annotations.Inject

@Inject
class SupportRepositoryImpl(
    private val httpClient: HttpClient,
    private val appDispatchers: AppDispatchers,
) : SupportRepository {
    override suspend fun getSupport(): SupportHome = withContext(appDispatchers.io) {
        httpClient.getApiData<SupportHomeResponse>("support").toDomain()
    }

    override suspend fun getTopic(slug: String): SupportTopicDetails = withContext(appDispatchers.io) {
        require(slug.isNotBlank())
        httpClient.getApiData<SupportTopicResponse>("support/topics") {
            url { appendPathSegments(slug, encodeSlash = true) }
        }.toDetails()
    }

    override suspend fun getArticle(slug: String): SupportArticle = withContext(appDispatchers.io) {
        require(slug.isNotBlank())
        httpClient.getApiData<SupportArticleResponse>("support/articles") {
            url { appendPathSegments(slug, encodeSlash = true) }
        }.toDomain()
    }
}
