package com.nesyou.popli.ui.profile.support

import com.nesyou.popli.domain.support.repositories.SupportRepository
import com.nesyou.popli.ui.navigation.HelpSupportScreen
import com.nesyou.popli.ui.navigation.ProfileScreen
import com.slack.circuit.test.CircuitReceiveTurbine
import com.slack.circuit.test.FakeNavigator
import com.slack.circuit.test.test
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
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

    @Test fun topicTapNavigatesToDedicatedScreenWithServerMetadata() = runTest {
        val repository = FakeSupportRepository()
        val navigator = FakeNavigator(HelpSupportScreen)
        presenter(repository, navigator).test {
            val loaded = awaitState { it.home != null }
            loaded.eventSink(HelpSupportEvent.OpenTopic("server-orders"))
            assertEquals(
                com.nesyou.popli.ui.navigation.SupportTopicScreen(
                    slug = "server-orders", title = "Server orders", description = "Live help", email = "support@example.test",
                ),
                navigator.awaitNextScreen(),
            )
            assertTrue(repository.topicRequests.isEmpty())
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
