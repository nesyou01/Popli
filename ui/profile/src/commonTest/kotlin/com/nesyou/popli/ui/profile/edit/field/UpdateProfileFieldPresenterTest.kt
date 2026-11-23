package com.nesyou.popli.ui.profile.edit.field

import com.nesyou.popli.ui.core.utils.LoadingManager
import com.nesyou.popli.ui.core.utils.LocalLoadingManager
import com.nesyou.popli.ui.navigation.EditProfileScreen
import com.nesyou.popli.ui.navigation.ProfileField
import com.nesyou.popli.ui.navigation.ProfileFieldResult
import com.nesyou.popli.ui.navigation.UpdateProfileFieldScreen
import com.nesyou.popli.ui.profile.edit.FakeEditProfileRepository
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
class UpdateProfileFieldPresenterTest {
    private lateinit var loadingManager: LoadingManager

    @BeforeTest fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        loadingManager = LoadingManager()
    }
    @AfterTest fun tearDown() { Dispatchers.resetMain() }

    @Test fun savePersistsBeforeReturningAndIgnoresDuplicateTaps() = runTest {
        val repository = FakeEditProfileRepository()
        val pending = CompletableDeferred<Unit>()
        repository.beforeUpdate = { pending.await() }
        val screen = UpdateProfileFieldScreen(field = ProfileField.Name, value = "Actual Buyer")
        val navigator = FakeNavigator(EditProfileScreen, screen)
        UpdateProfileFieldPresenter(navigator = navigator, screen = screen, repository = repository, profileRepository = repository).test(LocalLoadingManager provides loadingManager) {
            awaitItem().eventSink(UpdateProfileFieldEvent.ValueChanged("New Name"))
            val edited = awaitItem()
            edited.eventSink(UpdateProfileFieldEvent.Save)
            var saving = awaitItem()
            while (!saving.isSaving) saving = awaitItem()
            assertTrue(saving.isSaving)
            assertTrue(loadingManager.isLoading)
            edited.eventSink(UpdateProfileFieldEvent.Save)
            assertEquals(1, repository.updateCalls)
            assertEquals("Actual Buyer", repository.profile.name)
            pending.complete(Unit)
            assertEquals(ProfileFieldResult(field = ProfileField.Name, value = "New Name"), navigator.awaitPop().result)
            assertEquals("New Name", repository.profile.name)
            assertFalse(loadingManager.isLoading)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test fun failedSavePreservesDraftAndCanBeRetried() = runTest {
        val repository = FakeEditProfileRepository().apply { failure = com.nesyou.popli.data.core.exceptions.ApiException("offline") }
        val screen = UpdateProfileFieldScreen(field = ProfileField.Username, value = "actual_buyer")
        val navigator = FakeNavigator(EditProfileScreen, screen)
        UpdateProfileFieldPresenter(navigator = navigator, screen = screen, repository = repository, profileRepository = repository).test(LocalLoadingManager provides loadingManager) {
            awaitItem().eventSink(UpdateProfileFieldEvent.ValueChanged("new_buyer"))
            awaitItem().eventSink(UpdateProfileFieldEvent.Save)
            var failed = awaitItem()
            while (failed.error == null) failed = awaitItem()
            assertFalse(failed.isSaving)
            assertFalse(loadingManager.isLoading)
            assertEquals("new_buyer", failed.value)
            assertEquals("actual_buyer", repository.profile.username)
            repository.failure = null
            failed.eventSink(UpdateProfileFieldEvent.Save)
            assertEquals(ProfileFieldResult(field = ProfileField.Username, value = "new_buyer"), navigator.awaitPop().result)
            assertEquals("new_buyer", repository.profile.username)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test fun clearingOptionalFieldPreservesOtherOptionalField() = runTest {
        for (field in listOf(ProfileField.Phone, ProfileField.About)) {
            val repository = FakeEditProfileRepository()
            val screen = UpdateProfileFieldScreen(field = field, value = "Original")
            val navigator = FakeNavigator(EditProfileScreen, screen)
            UpdateProfileFieldPresenter(navigator = navigator, screen = screen, repository = repository, profileRepository = repository).test(LocalLoadingManager provides loadingManager) {
                awaitItem().eventSink(UpdateProfileFieldEvent.ValueChanged(""))
                awaitItem().eventSink(UpdateProfileFieldEvent.Save)
                navigator.awaitPop()
                assertEquals(0, repository.getCalls)
                if (field == ProfileField.Phone) {
                    assertNull(repository.profile.phoneNumber)
                    assertEquals("Keep my biography", repository.profile.bio)
                } else {
                    assertNull(repository.profile.bio)
                    assertEquals("+212612345678", repository.profile.phoneNumber)
                }
                cancelAndIgnoreRemainingEvents()
            }
        }
    }

    @Test fun passwordIsVerifiedByServerAndNeverReturnedInNavigationResult() = runTest {
        val repository = FakeEditProfileRepository()
        val screen = UpdateProfileFieldScreen(field = ProfileField.Password, value = "")
        val navigator = FakeNavigator(EditProfileScreen, screen)
        UpdateProfileFieldPresenter(navigator = navigator, screen = screen, repository = repository, profileRepository = repository).test(LocalLoadingManager provides loadingManager) {
            awaitItem().eventSink(UpdateProfileFieldEvent.ValueChanged("newPassword123"))
            awaitItem().eventSink(UpdateProfileFieldEvent.OldPasswordChanged("actualPassword456"))
            awaitItem().eventSink(UpdateProfileFieldEvent.ConfirmationChanged("newPassword123"))
            awaitItem().eventSink(UpdateProfileFieldEvent.Save)
            assertEquals(ProfileFieldResult(field = ProfileField.Password, value = ""), navigator.awaitPop().result)
            assertEquals(listOf("actualPassword456", "newPassword123", "newPassword123"), repository.passwordArguments)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test fun invalidSaveDoesNotCallRepositoryAndBackDiscardsDraft() = runTest {
        val repository = FakeEditProfileRepository()
        val screen = UpdateProfileFieldScreen(field = ProfileField.Username, value = "actual_buyer")
        val navigator = FakeNavigator(EditProfileScreen, screen)
        UpdateProfileFieldPresenter(navigator = navigator, screen = screen, repository = repository, profileRepository = repository).test(LocalLoadingManager provides loadingManager) {
            awaitItem().eventSink(UpdateProfileFieldEvent.ValueChanged("invalid username"))
            awaitItem().eventSink(UpdateProfileFieldEvent.Save)
            val invalid = awaitItem()
            assertFalse(invalid.validation.isValid)
            assertEquals(0, repository.updateCalls)
            invalid.eventSink(UpdateProfileFieldEvent.Back)
            assertNull(navigator.awaitPop().result)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
