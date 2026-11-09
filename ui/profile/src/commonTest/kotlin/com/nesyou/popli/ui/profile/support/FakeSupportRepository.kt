package com.nesyou.popli.ui.profile.support

import com.nesyou.popli.domain.models.ImmutableList
import com.nesyou.popli.domain.support.models.SupportArticle
import com.nesyou.popli.domain.support.models.SupportArticleSummary
import com.nesyou.popli.domain.support.models.SupportHome
import com.nesyou.popli.domain.support.models.SupportTopic
import com.nesyou.popli.domain.support.models.SupportTopicDetails
import com.nesyou.popli.domain.support.repositories.SupportRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred

internal class FakeSupportRepository : SupportRepository {
    var email: String? = "support@example.test"
    var emptyTopics = false
    var failHome = false
    var failTopic = false
    var failArticle = false
    var homeGate: CompletableDeferred<Unit>? = null
    var topicGate: CompletableDeferred<Unit>? = null
    var articleGate: CompletableDeferred<Unit>? = null
    var topicCancelled = false
    var articleCancelled = false
    val topicRequests = mutableListOf<String>()
    val articleRequests = mutableListOf<String>()

    override suspend fun getSupport(): SupportHome {
        homeGate?.await()
        if (failHome) error("Home unavailable")
        return SupportHome(email = email, topics = if (emptyTopics) ImmutableList() else ImmutableList(apiTopic))
    }
    override suspend fun getTopic(slug: String): SupportTopicDetails {
        topicRequests += slug
        try { topicGate?.await() } catch (exception: CancellationException) { topicCancelled = true; throw exception }
        if (failTopic) error("Topic unavailable")
        return SupportTopicDetails(topic = apiTopic.copy(slug = slug), articles = ImmutableList(apiSummary))
    }
    override suspend fun getArticle(slug: String): SupportArticle {
        articleRequests += slug
        try { articleGate?.await() } catch (exception: CancellationException) { articleCancelled = true; throw exception }
        if (failArticle) error("Article unavailable")
        return SupportArticle(id = 51, title = "Track order", slug = slug, summary = "Order help", body = "Live body.\n\nNext paragraph.", bodyFormat = "plain_text", topic = apiTopic)
    }
}
internal val apiTopic = SupportTopic(id = 31, title = "Server orders", slug = "server-orders", description = "Live help", icon = "package", iconUrl = "https://example.test/icons/package.svg")
internal val apiSummary = SupportArticleSummary(id = 51, title = "Track order", slug = "track-order", summary = "Order help")
