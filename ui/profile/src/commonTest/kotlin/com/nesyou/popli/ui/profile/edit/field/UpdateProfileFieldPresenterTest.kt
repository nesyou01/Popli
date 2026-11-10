package com.nesyou.popli.ui.profile.edit.field

import com.nesyou.popli.ui.navigation.EditProfileScreen
import com.nesyou.popli.ui.navigation.ProfileField
import com.nesyou.popli.ui.navigation.ProfileFieldResult
import com.nesyou.popli.ui.navigation.UpdateProfileFieldScreen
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
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class UpdateProfileFieldPresenterTest {
    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun saveReturnsChangedFieldToProfile() = runTest {
        val screen = UpdateProfileFieldScreen(field = ProfileField.Name, value = "Demo Buyer")
        val navigator = FakeNavigator(EditProfileScreen, screen)
        UpdateProfileFieldPresenter(navigator = navigator, screen = screen).test {
            val initial = awaitItem()
            assertEquals("Demo Buyer", initial.value)
            assertFalse(initial.canSave)
            initial.eventSink(UpdateProfileFieldEvent.ValueChanged("New Name"))
            val edited = awaitItem()
            assertTrue(edited.canSave)
            edited.eventSink(UpdateProfileFieldEvent.Save)
            assertEquals(
                ProfileFieldResult(field = ProfileField.Name, value = "New Name"),
                navigator.awaitPop().result,
            )
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun backDiscardsDraftWithoutReturningAnUpdate() = runTest {
        val screen = UpdateProfileFieldScreen(field = ProfileField.Username, value = "popli_demo")
        val navigator = FakeNavigator(EditProfileScreen, screen)
        UpdateProfileFieldPresenter(navigator = navigator, screen = screen).test {
            awaitItem().eventSink(UpdateProfileFieldEvent.ValueChanged("new_username"))
            awaitItem().eventSink(UpdateProfileFieldEvent.Back)
            assertNull(navigator.awaitPop().result)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun passwordCannotBeSavedWithoutOldPasswordAndConfirmation() = runTest {
        val screen = UpdateProfileFieldScreen(field = ProfileField.Password, value = "demo1234")
        val navigator = FakeNavigator(EditProfileScreen, screen)
        UpdateProfileFieldPresenter(navigator = navigator, screen = screen).test {
            awaitItem().eventSink(UpdateProfileFieldEvent.ValueChanged("newPassword123"))
            assertFalse(awaitItem().canSave)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun passwordRequiresMatchingOldPasswordAndConfirmationBeforeReturningNewPassword() = runTest {
        val screen = UpdateProfileFieldScreen(field = ProfileField.Password, value = "demo1234")
        val navigator = FakeNavigator(EditProfileScreen, screen)
        UpdateProfileFieldPresenter(navigator = navigator, screen = screen).test {
            val initial = awaitItem()
            assertEquals("", initial.value)
            assertEquals("", initial.oldPassword)
            assertEquals("", initial.confirmation)
            initial.eventSink(UpdateProfileFieldEvent.ValueChanged("newPassword123"))
            awaitItem().eventSink(UpdateProfileFieldEvent.ConfirmationChanged("different"))
            val mismatch = awaitItem()
            assertNull(mismatch.validation.confirmation)
            assertFalse(mismatch.canSave)
            mismatch.eventSink(UpdateProfileFieldEvent.Save)
            val submittedMismatch = awaitItem()
            assertFalse(submittedMismatch.validation.confirmation!!.isValid)
            submittedMismatch.eventSink(UpdateProfileFieldEvent.ConfirmationChanged("newPassword123"))
            awaitItem().eventSink(UpdateProfileFieldEvent.OldPasswordChanged("wrongPassword"))
            val wrongOld = awaitItem()
            assertNull(wrongOld.validation.oldPassword)
            assertFalse(wrongOld.canSave)
            wrongOld.eventSink(UpdateProfileFieldEvent.Save)
            val submittedOld = awaitItem()
            assertFalse(submittedOld.validation.oldPassword!!.isValid)
            submittedOld.eventSink(UpdateProfileFieldEvent.OldPasswordChanged("demo1234"))
            val valid = awaitItem()
            assertTrue(valid.canSave)
            assertNull(valid.validation.oldPassword)
            assertTrue(valid.validation.confirmation!!.isValid)
            valid.eventSink(UpdateProfileFieldEvent.Save)
            assertEquals(
                ProfileFieldResult(field = ProfileField.Password, value = "newPassword123"),
                navigator.awaitPop().result,
            )
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun invalidPasswordSaveDoesNotReturnAnUpdate() = runTest {
        val screen = UpdateProfileFieldScreen(field = ProfileField.Password, value = "demo1234")
        val navigator = FakeNavigator(EditProfileScreen, screen)
        UpdateProfileFieldPresenter(navigator = navigator, screen = screen).test {
            awaitItem().eventSink(UpdateProfileFieldEvent.ValueChanged("newPassword123"))
            val invalid = awaitItem()
            invalid.eventSink(UpdateProfileFieldEvent.Save)
            awaitItem().eventSink(UpdateProfileFieldEvent.Back)
            assertNull(navigator.awaitPop().result)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun requiredFieldsRejectBlankDraftsButPhoneAndBiographyCanBeCleared() = runTest {
        for (field in ProfileField.entries.filter { it != ProfileField.Password }) {
            val screen = UpdateProfileFieldScreen(field = field, value = "Original")
            val navigator = FakeNavigator(EditProfileScreen, screen)
            UpdateProfileFieldPresenter(navigator = navigator, screen = screen).test {
                awaitItem().eventSink(UpdateProfileFieldEvent.ValueChanged(""))
                val edited = awaitItem()
                assertEquals(field == ProfileField.About || field == ProfileField.Phone, edited.canSave)
                cancelAndIgnoreRemainingEvents()
            }
        }
    }

    @Test
    fun validationAppearsOnSaveAndClearsWhenTheInputChanges() = runTest {
        val screen = UpdateProfileFieldScreen(field = ProfileField.Username, value = "buyer")
        val navigator = FakeNavigator(EditProfileScreen, screen)
        UpdateProfileFieldPresenter(navigator = navigator, screen = screen).test {
            val initial = awaitItem()
            assertNull(initial.validation.value)
            initial.eventSink(UpdateProfileFieldEvent.ValueChanged("invalid username"))
            val invalid = awaitItem()
            assertNull(invalid.validation.value)
            assertFalse(invalid.canSave)
            invalid.eventSink(UpdateProfileFieldEvent.Save)
            val submitted = awaitItem()
            assertFalse(submitted.validation.value!!.isValid)
            submitted.eventSink(UpdateProfileFieldEvent.ValueChanged("new_buyer"))
            val corrected = awaitItem()
            assertNull(corrected.validation.value)
            assertTrue(corrected.canSave)
            corrected.eventSink(UpdateProfileFieldEvent.Save)
            assertEquals(
                ProfileFieldResult(field = ProfileField.Username, value = "new_buyer"),
                navigator.awaitPop().result,
            )
            cancelAndIgnoreRemainingEvents()
        }
    }

}
