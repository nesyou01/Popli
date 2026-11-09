package com.nesyou.popli.ui.profile.support

import com.nesyou.popli.domain.models.ImmutableList
import com.nesyou.popli.domain.support.models.SupportArticle
import com.nesyou.popli.domain.support.models.SupportArticleSummary
import com.nesyou.popli.domain.support.models.SupportHome
import com.nesyou.popli.domain.support.models.SupportTopic
import com.nesyou.popli.domain.support.models.SupportTopicDetails
import com.nesyou.popli.domain.support.repositories.SupportRepository
import com.nesyou.popli.ui.navigation.HelpSupportScreen
import com.nesyou.popli.ui.navigation.ProfileScreen
import com.slack.circuit.test.CircuitReceiveTurbine
import com.slack.circuit.test.FakeNavigator
import com.slack.circuit.test.test
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class HelpSupportPresenterTest {
    @BeforeTest fun setUp() { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    @AfterTest fun tearDown() { Dispatchers.resetMain() }

    @Test fun loadsServerTopicsAndEmailAfterLoading() = runTest {
        val repository = FakeSupportRepository().apply { homeGate = CompletableDeferred() }
        presenter(repository).test {
            val loading = awaitItem()
            assertTrue(loading.isLoading)
            assertNull(loading.home)
            repository.homeGate!!.complete(Unit)
            val loaded = awaitState { it.home != null && !it.isLoading }
            assertEquals("support@example.test", loaded.email)
            assertEquals("Server orders", loaded.home?.topics?.single()?.title)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test fun retriesHomeFailureWithoutInventingTopicsOrEmail() = runTest {
        val repository = FakeSupportRepository().apply { failHome = true; email = null; emptyTopics = true }
        presenter(repository).test {
            val failed = awaitState { it.hasError && !it.isLoading }
            assertNull(failed.home)
            repository.failHome = false
            failed.eventSink(HelpSupportEvent.Retry)
            val loaded = awaitState { it.home != null && !it.isLoading }
            assertNull(loaded.email)
            assertTrue(loaded.home!!.topics.isEmpty())
            assertFalse(loaded.hasError)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test fun topicAndArticleLoadBySlugAndRetryIndependently() = runTest {
        val repository = FakeSupportRepository().apply { failTopic = true; failArticle = true }
        presenter(repository).test {
            val loaded = awaitState { it.home != null }
            loaded.eventSink(HelpSupportEvent.OpenTopic("server-orders"))
            val failedTopic = awaitState { it.hasTopicError && !it.isLoadingTopic }
            repository.failTopic = false
            failedTopic.eventSink(HelpSupportEvent.RetryTopic)
            val topic = awaitState { it.topic != null && !it.isLoadingTopic }
            assertEquals(listOf("server-orders", "server-orders"), repository.topicRequests)
            assertEquals("Track order", topic.topic?.articles?.single()?.title)
            topic.eventSink(HelpSupportEvent.OpenArticle("track-order"))
            val failedArticle = awaitState { it.hasArticleError && !it.isLoadingArticle }
            repository.failArticle = false
            failedArticle.eventSink(HelpSupportEvent.RetryArticle)
            val article = awaitState { it.article != null && !it.isLoadingArticle }
            assertEquals(listOf("track-order", "track-order"), repository.articleRequests)
            assertEquals("Live body.\n\nNext paragraph.", article.article?.body)
            article.eventSink(HelpSupportEvent.Back)
            val back = awaitState { it.selectedArticleSlug == null }
            assertEquals("server-orders", back.selectedTopicSlug)
            back.eventSink(HelpSupportEvent.CloseDetails)
            awaitState { it.selectedTopicSlug == null }
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test fun showsDetailLoadingAndCancelsClosedRequests() = runTest {
        val repository = FakeSupportRepository().apply { topicGate = CompletableDeferred(); articleGate = CompletableDeferred() }
        presenter(repository).test {
            val loaded = awaitState { it.home != null }
            loaded.eventSink(HelpSupportEvent.OpenTopic("server-orders"))
            val loading = awaitState { it.isLoadingTopic }
            assertNull(loading.topic)
            repository.topicGate!!.complete(Unit)
            val topic = awaitState { it.topic != null && !it.isLoadingTopic }
            topic.eventSink(HelpSupportEvent.OpenArticle("track-order"))
            val articleLoading = awaitState { it.isLoadingArticle }
            assertNull(articleLoading.article)
            runCurrent()
            articleLoading.eventSink(HelpSupportEvent.CloseDetails)
            awaitState { it.selectedTopicSlug == null }
            runCurrent()
            assertTrue(repository.articleCancelled)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test fun switchingTopicsCancelsObsoleteRequestAndClearsOldDetails() = runTest {
        val repository = FakeSupportRepository().apply { topicGate = CompletableDeferred() }
        presenter(repository).test {
            val loaded = awaitState { it.home != null }
            loaded.eventSink(HelpSupportEvent.OpenTopic("server-orders"))
            val loading = awaitState { it.isLoadingTopic }
            runCurrent()
            repository.topicGate = null
            loading.eventSink(HelpSupportEvent.OpenTopic("payments"))
            val next = awaitState { it.topic?.topic?.slug == "payments" }
            assertEquals("payments", next.selectedTopicSlug)
            assertTrue(repository.topicCancelled)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test fun backReturnsToProfile() = runTest {
        val navigator = FakeNavigator(ProfileScreen, HelpSupportScreen)
        presenter(FakeSupportRepository(), navigator).test {
            awaitState { it.home != null }.eventSink(HelpSupportEvent.Back)
            assertEquals(HelpSupportScreen, navigator.awaitPop().poppedScreen)
            cancelAndIgnoreRemainingEvents()
        }
    }

    private fun presenter(repository: SupportRepository, navigator: FakeNavigator = FakeNavigator(HelpSupportScreen)) =
        HelpSupportPresenter(navigator = navigator, repository = repository)

    private suspend fun CircuitReceiveTurbine<HelpSupportState>.awaitState(predicate: (HelpSupportState) -> Boolean): HelpSupportState {
        while (true) { val state = awaitItem(); if (predicate(state)) return state }
    }
}

private class FakeSupportRepository : SupportRepository {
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
private val apiTopic = SupportTopic(id = 31, title = "Server orders", slug = "server-orders", description = "Live help", icon = "package")
private val apiSummary = SupportArticleSummary(id = 51, title = "Track order", slug = "track-order", summary = "Order help")
