package com.nesyou.popli.ui.profile.support

import com.nesyou.popli.ui.navigation.HelpSupportScreen
import com.nesyou.popli.ui.navigation.ProfileScreen
import com.slack.circuit.test.FakeNavigator
import com.slack.circuit.test.test
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class HelpSupportPresenterTest {
    @BeforeTest
    fun setUp() { Dispatchers.setMain(UnconfinedTestDispatcher()) }

    @AfterTest
    fun tearDown() { Dispatchers.resetMain() }

    @Test
    fun topicSelectionOpensTheRequestedDummyArticleAndCanBeDismissed() = runTest {
        HelpSupportPresenter(FakeNavigator(HelpSupportScreen)).test {
            var state = awaitItem()
            assertNull(state.selectedArticle)
            for (article in SupportArticle.entries) {
                state.eventSink(HelpSupportEvent.OpenArticle(article))
                state = awaitItem()
                assertEquals(article, state.selectedArticle)
                state.eventSink(HelpSupportEvent.DismissArticle)
                state = awaitItem()
                assertNull(state.selectedArticle)
            }
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun backReturnsToProfile() = runTest {
        val navigator = FakeNavigator(ProfileScreen, HelpSupportScreen)
        HelpSupportPresenter(navigator).test {
            awaitItem().eventSink(HelpSupportEvent.Back)
            assertEquals(HelpSupportScreen, navigator.awaitPop().poppedScreen)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
