package com.nesyou.popli.ui.profile.edit

import androidx.lifecycle.compose.LocalLifecycleOwner
import com.nesyou.popli.domain.sell.models.ListingMedia
import com.nesyou.popli.ui.core.utils.LoadingManager
import com.nesyou.popli.ui.core.utils.LocalLoadingManager
import com.nesyou.popli.ui.navigation.EditProfileScreen
import com.nesyou.popli.ui.navigation.ProfileUpdatedResult
import com.nesyou.popli.ui.profile.resumedLifecycleOwner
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

    @Test fun loadsOnlyStoredUserWithoutFetchingProfile() = runTest {
        val repository = FakeEditProfileRepository()
        repository.storedProfile = repository.profile.copy(name = "Stored Buyer")
        repository.failure = com.nesyou.popli.data.core.exceptions.ApiException("Backend must not be called")
        EditProfilePresenter(navigator = FakeNavigator(EditProfileScreen), repository = repository, profileRepository = repository).test(LocalLifecycleOwner provides resumedLifecycleOwner(), LocalLoadingManager provides loadingManager) {
            var loaded = awaitItem()
            while (loaded.profile == null) loaded = awaitItem()
            assertEquals("Stored Buyer", loaded.profile.name)
            assertEquals(0, repository.getCalls)
            assertEquals(1, repository.storedSubscriptions)
            loaded.eventSink(EditProfileEvent.PhotoReadFailed)
            awaitItem()
            assertEquals(1, repository.storedSubscriptions)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test fun observesStoredUserChangesWithoutRefreshingOrFetchingProfile() = runTest {
        val repository = FakeEditProfileRepository()
        EditProfilePresenter(navigator = FakeNavigator(EditProfileScreen), repository = repository, profileRepository = repository).test(LocalLifecycleOwner provides resumedLifecycleOwner(), LocalLoadingManager provides loadingManager) {
            var loaded = awaitItem()
            while (loaded.profile == null) loaded = awaitItem()
            repository.storedProfile = repository.profile.copy(name = "Updated In Storage")
            var updated = awaitItem()
            while (updated.profile?.name != "Updated In Storage") updated = awaitItem()
            assertEquals(0, repository.getCalls)
            assertEquals(0, repository.storedReads)
            assertEquals(1, repository.storedSubscriptions)
            repository.storedProfile = null
            var cleared = awaitItem()
            while (cleared.profile != null) cleared = awaitItem()
            assertNull(cleared.profile)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test fun missingStoredUserDoesNotFetchBackend() = runTest {
        val repository = FakeEditProfileRepository().apply { storedProfile = null }
        EditProfilePresenter(navigator = FakeNavigator(EditProfileScreen), repository = repository, profileRepository = repository).test(LocalLifecycleOwner provides resumedLifecycleOwner(), LocalLoadingManager provides loadingManager) {
            val loaded = awaitItem()
            assertNull(loaded.profile)
            assertEquals(0, repository.getCalls)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test fun avatarUploadRefreshesStoredUserFromBackendBeforeUpdatingScreen() = runTest {
        val repository = FakeEditProfileRepository()
        repository.refreshedProfile = repository.profile.copy(
            name = "Server Buyer",
            avatarUrl = "https://example.com/canonical-avatar.jpg",
        )
        repository.beforeGet = {
            assertNotNull(repository.avatar)
            assertTrue(loadingManager.isLoading)
        }
        val navigator = FakeNavigator(EditProfileScreen)
        val photo = ListingMedia(fileName = "avatar.jpg", contentType = "image/jpeg", bytes = byteArrayOf(1, 2, 3))
        EditProfilePresenter(navigator = navigator, repository = repository, profileRepository = repository).test(LocalLifecycleOwner provides resumedLifecycleOwner(), LocalLoadingManager provides loadingManager) {
            var loaded = awaitItem()
            while (loaded.profile == null) loaded = awaitItem()
            loaded.eventSink(EditProfileEvent.PhotoSelected(photo))
            var updated = awaitItem()
            while (updated.profile?.avatarUrl != "https://example.com/canonical-avatar.jpg") updated = awaitItem()
            assertContentEquals(byteArrayOf(1, 2, 3), repository.avatar?.first)
            assertEquals("avatar.jpg", repository.avatar?.second)
            assertEquals("image/jpeg", repository.avatar?.third)
            assertEquals(1, repository.getCalls)
            assertEquals("Server Buyer", updated.profile.name)
            assertEquals("https://example.com/canonical-avatar.jpg", repository.storedProfile?.avatarUrl)
            assertEquals(1, repository.storedSubscriptions)
            assertEquals(0, repository.storedReads)
            updated.eventSink(EditProfileEvent.Back)
            assertEquals(ProfileUpdatedResult, navigator.awaitPop().result)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test fun backendRefreshFailureKeepsUploadedAvatarAndReleasesLoading() = runTest {
        val repository = FakeEditProfileRepository().apply {
            profileFailure = com.nesyou.popli.data.core.exceptions.ApiException("Profile refresh failed")
        }
        val photo = ListingMedia(fileName = "avatar.jpg", contentType = "image/jpeg", bytes = byteArrayOf(1))
        EditProfilePresenter(navigator = FakeNavigator(EditProfileScreen), repository = repository, profileRepository = repository).test(LocalLifecycleOwner provides resumedLifecycleOwner(), LocalLoadingManager provides loadingManager) {
            var loaded = awaitItem()
            while (loaded.profile == null) loaded = awaitItem()
            loaded.eventSink(EditProfileEvent.PhotoSelected(photo))
            var failed = awaitItem()
            while (failed.uploadError == null || failed.isUploading) failed = awaitItem()
            assertEquals("Profile refresh failed", failed.uploadError)
            assertEquals("https://example.com/new-avatar.jpg", failed.profile?.avatarUrl)
            assertFalse(loadingManager.isLoading)
            assertEquals(1, repository.getCalls)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test fun failedUploadPreservesAvatarAndAllowsRetryWithoutDuplicateRequests() = runTest {
        val repository = FakeEditProfileRepository()
        val pending = CompletableDeferred<Unit>()
        repository.beforeUpdate = { pending.await() }
        repository.failure = null
        val photo = ListingMedia(fileName = "avatar.png", contentType = "image/png", bytes = byteArrayOf(4, 5))
        EditProfilePresenter(navigator = FakeNavigator(EditProfileScreen), repository = repository, profileRepository = repository).test(LocalLifecycleOwner provides resumedLifecycleOwner(), LocalLoadingManager provides loadingManager) {
            var loaded = awaitItem()
            while (loaded.profile == null) loaded = awaitItem()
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
            assertEquals("https://example.com/avatar.jpg", failed.profile?.avatarUrl)
            repository.failure = null
            failed.eventSink(EditProfileEvent.PhotoSelected(photo))
            var updated = awaitItem()
            while (updated.profile?.avatarUrl != "https://example.com/new-avatar.jpg" || updated.isUploading) updated = awaitItem()
            assertNull(updated.uploadError)
            assertFalse(loadingManager.isLoading)
            assertEquals(2, repository.updateCalls)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test fun oversizedAvatarIsRejectedWithoutUploading() = runTest {
        val repository = FakeEditProfileRepository()
        EditProfilePresenter(navigator = FakeNavigator(EditProfileScreen), repository = repository, profileRepository = repository).test(LocalLifecycleOwner provides resumedLifecycleOwner(), LocalLoadingManager provides loadingManager) {
            var loaded = awaitItem()
            while (loaded.profile == null) loaded = awaitItem()
            loaded.eventSink(EditProfileEvent.PhotoSelected(ListingMedia(fileName = "large.jpg", contentType = "image/jpeg", bytes = ByteArray(2 * 1024 * 1024 + 1))))
            val failed = awaitItem()
            assertNotNull(failed.photoError)
            assertEquals(0, repository.updateCalls)
            assertEquals("https://example.com/avatar.jpg", failed.profile?.avatarUrl)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
