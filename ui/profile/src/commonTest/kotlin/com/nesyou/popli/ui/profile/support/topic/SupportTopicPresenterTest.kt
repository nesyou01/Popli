package com.nesyou.popli.ui.profile.support.topic

import com.nesyou.popli.ui.navigation.HelpSupportScreen
import com.nesyou.popli.ui.navigation.SupportTopicScreen
import com.nesyou.popli.ui.profile.support.FakeSupportRepository
import com.slack.circuit.test.CircuitReceiveTurbine
import com.slack.circuit.test.FakeNavigator
import com.slack.circuit.test.test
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
class SupportTopicPresenterTest {
    private val screen = SupportTopicScreen(slug = "server-orders", title = "Orders", description = "Help", email = "support@example.test")
    @BeforeTest fun setUp() { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    @AfterTest fun tearDown() { Dispatchers.resetMain() }

    @Test fun loadsTopicQuestionsAndExpandsFullApiAnswer() = runTest {
        val repository = FakeSupportRepository().apply { topicGate = CompletableDeferred(); articleGate = CompletableDeferred() }
        presenter(repository).test {
            val loading = awaitItem()
            assertTrue(loading.isLoading)
            assertEquals("Orders", loading.title)
            repository.topicGate!!.complete(Unit)
            val loaded = awaitState { it.topic != null && !it.isLoading }
            assertEquals("Server orders", loaded.title)
            assertEquals("Live help", loaded.description)
            assertEquals("support@example.test", loaded.email)
            loaded.eventSink(SupportTopicEvent.ToggleArticle("track-order"))
            val expanding = awaitState { it.expandedSlug == "track-order" && it.isLoadingArticle }
            assertNull(expanding.article)
            repository.articleGate!!.complete(Unit)
            val answer = awaitState { it.article != null && !it.isLoadingArticle }
            assertEquals("Live body.\n\nNext paragraph.", answer.article?.body)
            assertEquals(listOf("track-order"), repository.articleRequests)
            answer.eventSink(SupportTopicEvent.ToggleArticle("track-order"))
            awaitState { it.expandedSlug == null }
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test fun retriesFailedTopicAndAnswerRequests() = runTest {
        val repository = FakeSupportRepository().apply { failTopic = true; failArticle = true }
        presenter(repository).test {
            val failed = awaitState { it.hasError && !it.isLoading }
            repository.failTopic = false
            failed.eventSink(SupportTopicEvent.Retry)
            val loaded = awaitState { it.topic != null && !it.isLoading }
            loaded.eventSink(SupportTopicEvent.ToggleArticle("track-order"))
            val failedArticle = awaitState { it.hasArticleError && !it.isLoadingArticle }
            repository.failArticle = false
            failedArticle.eventSink(SupportTopicEvent.RetryArticle)
            val answer = awaitState { it.article != null && !it.isLoadingArticle }
            assertFalse(answer.hasArticleError)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test fun collapsingQuestionCancelsItsAnswerRequest() = runTest {
        val repository = FakeSupportRepository().apply { articleGate = CompletableDeferred() }
        presenter(repository).test {
            val loaded = awaitState { it.topic != null }
            loaded.eventSink(SupportTopicEvent.ToggleArticle("track-order"))
            val expanding = awaitState { it.isLoadingArticle }
            runCurrent()
            expanding.eventSink(SupportTopicEvent.ToggleArticle("track-order"))
            awaitState { it.expandedSlug == null }
            runCurrent()
            assertTrue(repository.articleCancelled)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test fun backReturnsToSupportHome() = runTest {
        val navigator = FakeNavigator(HelpSupportScreen, screen)
        presenter(FakeSupportRepository(), navigator).test {
            awaitState { it.topic != null }.eventSink(SupportTopicEvent.Back)
            assertEquals(screen, navigator.awaitPop().poppedScreen)
            cancelAndIgnoreRemainingEvents()
        }
    }

    private fun presenter(repository: FakeSupportRepository, navigator: FakeNavigator = FakeNavigator(HelpSupportScreen, screen)) =
        SupportTopicPresenter(navigator = navigator, screen = screen, repository = repository)

    private suspend fun CircuitReceiveTurbine<SupportTopicState>.awaitState(predicate: (SupportTopicState) -> Boolean): SupportTopicState {
        while (true) { val state = awaitItem(); if (predicate(state)) return state }
    }
}
