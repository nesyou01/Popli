package com.nesyou.popli.ui.profile.edit

import com.nesyou.popli.domain.sell.models.ListingMedia
import com.nesyou.popli.ui.core.utils.LoadingManager
import com.nesyou.popli.ui.core.utils.LocalLoadingManager
import com.nesyou.popli.ui.navigation.EditProfileScreen
import com.nesyou.popli.ui.navigation.ProfileUpdatedResult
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
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class EditProfilePresenterTest {
    private lateinit var loadingManager: LoadingManager

    @BeforeTest fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        loadingManager = LoadingManager()
    }
    @AfterTest fun tearDown() { Dispatchers.resetMain() }

    @Test fun loadsAuthenticatedUserAndRetriesFailedLoad() = runTest {
        val repository = FakeEditProfileRepository().apply { failure = com.nesyou.popli.data.core.exceptions.ApiException("offline") }
        EditProfilePresenter(navigator = FakeNavigator(EditProfileScreen), repository = repository).test(LocalLoadingManager provides loadingManager) {
            var failed = awaitItem()
            while (failed.loadError == null) failed = awaitItem()
            assertNull(failed.user)
            repository.failure = null
            failed.eventSink(EditProfileEvent.Retry)
            var loaded = awaitItem()
            while (loaded.user == null) loaded = awaitItem()
            assertEquals("Actual Buyer", loaded.user.name)
            assertEquals("https://example.com/avatar.jpg", loaded.user.avatarUrl)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test fun avatarUploadUpdatesUserAndReturnsProfileChange() = runTest {
        val repository = FakeEditProfileRepository()
        val navigator = FakeNavigator(EditProfileScreen)
        val photo = ListingMedia(fileName = "avatar.jpg", contentType = "image/jpeg", bytes = byteArrayOf(1, 2, 3))
        EditProfilePresenter(navigator = navigator, repository = repository).test(LocalLoadingManager provides loadingManager) {
            var loaded = awaitItem()
            while (loaded.user == null) loaded = awaitItem()
            loaded.eventSink(EditProfileEvent.PhotoSelected(photo))
            var updated = awaitItem()
            while (updated.user?.avatarUrl != "https://example.com/new-avatar.jpg") updated = awaitItem()
            assertContentEquals(byteArrayOf(1, 2, 3), repository.avatar?.first)
            assertEquals("avatar.jpg", repository.avatar?.second)
            assertEquals("image/jpeg", repository.avatar?.third)
            updated.eventSink(EditProfileEvent.Back)
            assertEquals(ProfileUpdatedResult, navigator.awaitPop().result)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test fun failedUploadPreservesAvatarAndAllowsRetryWithoutDuplicateRequests() = runTest {
        val repository = FakeEditProfileRepository()
        val pending = CompletableDeferred<Unit>()
        repository.beforeUpdate = { pending.await() }
        repository.failure = null
        val photo = ListingMedia(fileName = "avatar.png", contentType = "image/png", bytes = byteArrayOf(4, 5))
        EditProfilePresenter(navigator = FakeNavigator(EditProfileScreen), repository = repository).test(LocalLoadingManager provides loadingManager) {
            var loaded = awaitItem()
            while (loaded.user == null || loaded.isLoading) loaded = awaitItem()
            repository.failure = com.nesyou.popli.data.core.exceptions.ApiException("Upload failed")
            loaded.eventSink(EditProfileEvent.PhotoSelected(photo))
            var uploading = awaitItem()
            while (!uploading.isUploading) uploading = awaitItem()
            assertTrue(loadingManager.isLoading)
            loaded.eventSink(EditProfileEvent.PhotoSelected(photo))
            assertEquals(1, repository.updateCalls)
            pending.complete(Unit)
            var failed = awaitItem()
            while (failed.uploadError == null || failed.isUploading) failed = awaitItem()
            assertFalse(loadingManager.isLoading)
            assertEquals("Upload failed", failed.uploadError)
            assertEquals("https://example.com/avatar.jpg", failed.user?.avatarUrl)
            repository.failure = null
            failed.eventSink(EditProfileEvent.PhotoSelected(photo))
            var updated = awaitItem()
            while (updated.user?.avatarUrl != "https://example.com/new-avatar.jpg" || updated.isUploading) updated = awaitItem()
            assertNull(updated.uploadError)
            assertFalse(loadingManager.isLoading)
            assertEquals(2, repository.updateCalls)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test fun oversizedAvatarIsRejectedWithoutUploading() = runTest {
        val repository = FakeEditProfileRepository()
        EditProfilePresenter(navigator = FakeNavigator(EditProfileScreen), repository = repository).test(LocalLoadingManager provides loadingManager) {
            var loaded = awaitItem()
            while (loaded.user == null) loaded = awaitItem()
            loaded.eventSink(EditProfileEvent.PhotoSelected(ListingMedia(fileName = "large.jpg", contentType = "image/jpeg", bytes = ByteArray(2 * 1024 * 1024 + 1))))
            val failed = awaitItem()
            assertNotNull(failed.photoError)
            assertEquals(0, repository.updateCalls)
            assertEquals("https://example.com/avatar.jpg", failed.user?.avatarUrl)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
