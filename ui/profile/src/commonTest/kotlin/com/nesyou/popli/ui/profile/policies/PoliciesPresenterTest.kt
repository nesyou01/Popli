package com.nesyou.popli.ui.profile.policies

import com.nesyou.popli.domain.models.ImmutableList
import com.nesyou.popli.domain.policies.models.Policy
import com.nesyou.popli.domain.policies.models.PolicyDetails
import com.nesyou.popli.domain.policies.repositories.PoliciesRepository
import com.nesyou.popli.ui.navigation.PolicyScreen
import com.nesyou.popli.ui.navigation.ProfileScreen
import com.nesyou.popli.ui.navigation.TermsPoliciesScreen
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
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class PoliciesPresenterTest {
    @BeforeTest fun setUp() { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    @AfterTest fun tearDown() { Dispatchers.resetMain() }

    @Test fun loadsServerPoliciesAfterLoading() = runTest {
        val repository = FakePoliciesRepository().apply { gate = CompletableDeferred() }
        TermsPoliciesPresenter(navigator = FakeNavigator(TermsPoliciesScreen), repository = repository).test {
            assertTrue(awaitItem().isLoading)
            repository.gate!!.complete(Unit)
            val loaded = awaitState { !it.isLoading }
            assertEquals("Privacy", assertNotNull(loaded.policies).single().title)
            assertFalse(loaded.hasError)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test fun retriesFailureAndAllowsAnEmptyList() = runTest {
        val repository = FakePoliciesRepository().apply { fail = true }
        TermsPoliciesPresenter(navigator = FakeNavigator(TermsPoliciesScreen), repository = repository).test {
            val failed = awaitState { it.hasError && !it.isLoading }
            assertNull(failed.policies)
            repository.fail = false
            repository.policies = ImmutableList(emptyList())
            failed.eventSink(TermsPoliciesEvent.Retry)
            val loaded = awaitState { !it.hasError && !it.isLoading }
            assertTrue(assertNotNull(loaded.policies).isEmpty())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test fun policyTapNavigatesWithServerIdAndTitleAndBackReturnsToProfile() = runTest {
        val navigator = FakeNavigator(ProfileScreen, TermsPoliciesScreen)
        TermsPoliciesPresenter(navigator = navigator, repository = FakePoliciesRepository()).test {
            val loaded = awaitState { !it.isLoading }
            loaded.eventSink(TermsPoliciesEvent.OpenPolicy(42L))
            assertEquals(PolicyScreen(id = 42L, title = "Privacy"), navigator.awaitNextScreen())
            loaded.eventSink(TermsPoliciesEvent.Back)
            navigator.awaitPop()
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test fun detailsLoadByIdAndRetryWithServerTitleAndHtml() = runTest {
        val repository = FakePoliciesRepository().apply { fail = true }
        val screen = PolicyScreen(id = 42L, title = "Old title")
        PolicyPresenter(navigator = FakeNavigator(screen), screen = screen, repository = repository).test {
            val failed = awaitDetailState { it.hasError && !it.isLoading }
            assertNull(failed.details)
            assertEquals("Old title", failed.title)
            repository.fail = false
            failed.eventSink(PolicyEvent.Retry)
            val loaded = awaitDetailState { it.details != null && !it.isLoading }
            assertEquals(listOf(42L, 42L), repository.requests)
            assertEquals("Privacy", loaded.title)
            assertEquals("<p>Server content</p>", loaded.details!!.body)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test fun detailBackReturnsToPolicyList() = runTest {
        val screen = PolicyScreen(id = 42L)
        val navigator = FakeNavigator(TermsPoliciesScreen, screen)
        PolicyPresenter(navigator = navigator, screen = screen, repository = FakePoliciesRepository()).test {
            awaitDetailState { !it.isLoading }.eventSink(PolicyEvent.Back)
            assertEquals(screen, navigator.awaitPop().poppedScreen)
            cancelAndIgnoreRemainingEvents()
        }
    }

    private suspend fun CircuitReceiveTurbine<TermsPoliciesState>.awaitState(predicate: (TermsPoliciesState) -> Boolean): TermsPoliciesState {
        while (true) { val state = awaitItem(); if (predicate(state)) return state }
    }
    private suspend fun CircuitReceiveTurbine<PolicyState>.awaitDetailState(predicate: (PolicyState) -> Boolean): PolicyState {
        while (true) { val state = awaitItem(); if (predicate(state)) return state }
    }
}

private class FakePoliciesRepository : PoliciesRepository {
    var gate: CompletableDeferred<Unit>? = null
    var fail = false
    val requests = mutableListOf<Long>()
    var policies = ImmutableList(listOf(policy))
    override suspend fun getPolicies(): ImmutableList<Policy> {
        gate?.await()
        if (fail) error("Offline")
        return policies
    }
    override suspend fun getPolicy(id: Long): PolicyDetails {
        requests += id
        if (fail) error("Offline")
        return PolicyDetails(policy = policy, body = "<p>Server content</p>", bodyFormat = "html", updatedAt = null)
    }
}

private val policy = Policy(
    id = 42L, title = "Privacy", slug = "privacy", description = "Your data",
    icon = "shield", iconUrl = "https://example.test/shield.svg", effectiveAt = null,
)
