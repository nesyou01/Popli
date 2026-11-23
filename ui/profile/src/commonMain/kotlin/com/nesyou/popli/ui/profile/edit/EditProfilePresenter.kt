package com.nesyou.popli.ui.profile.edit

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nesyou.popli.domain.user.repositories.EditProfileRepository
import com.nesyou.popli.domain.user.repositories.ProfileRepository
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.avatar_upload_error
import com.nesyou.popli.ui.common.media.isValidImageUpload
import com.nesyou.popli.ui.common.utils.localizedMessage
import com.nesyou.popli.ui.core.utils.currentLoadingManager
import com.nesyou.popli.ui.navigation.EditProfileScreen
import com.nesyou.popli.ui.navigation.ProfileField
import com.nesyou.popli.ui.navigation.ProfileFieldResult
import com.nesyou.popli.ui.navigation.ProfileUpdatedResult
import com.nesyou.popli.ui.navigation.UpdateProfileFieldScreen
import com.slack.circuit.retained.rememberRetained
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.Navigator
import com.slack.circuit.runtime.presenter.Presenter
import com.slack.circuit.runtime.rememberAnsweringNavigator
import com.slack.circuit.runtime.screen.Screen
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import me.tatarka.inject.annotations.Assisted
import me.tatarka.inject.annotations.Inject
import org.jetbrains.compose.resources.StringResource

@Inject
class EditProfilePresenter(
    @Assisted private val navigator: Navigator,
    private val repository: EditProfileRepository,
    private val profileRepository: ProfileRepository,
) : Presenter<EditProfileState> {

    @Composable
    override fun present(): EditProfileState {
        val profile by remember(profileRepository::observeStoredProfile)
            .collectAsStateWithLifecycle(null)
        var changed by rememberRetained { mutableStateOf(false) }
        var isUploading by remember { mutableStateOf(false) }
        var uploadError by remember { mutableStateOf<String?>(null) }
        var photoError by remember { mutableStateOf<StringResource?>(null) }
        val scope = rememberCoroutineScope()
        val loadingManager = currentLoadingManager
        val fieldNavigator = rememberAnsweringNavigator<ProfileFieldResult>(navigator) {
            changed = true
        }

        return EditProfileState(
            profile = profile,
            isUploading = isUploading,
            uploadError = uploadError,
            photoError = photoError,
        ) { event ->
            when (event) {
                EditProfileEvent.Back ->
                    if (!isUploading)
                        navigator.pop(if (changed) ProfileUpdatedResult else null)

                EditProfileEvent.PhotoReadFailed -> photoError = Res.string.avatar_upload_error
                is EditProfileEvent.PhotoSelected -> if (profile != null && !isUploading) {
                    val photo = event.photo
                    uploadError = null
                    photoError = null
                    if (!photo.isValidImageUpload(maxBytes = 2 * 1024 * 1024)) {
                        photoError = Res.string.avatar_upload_error
                    } else {
                        isUploading = true
                        scope.launch {
                            try {
                                loadingManager.withLoading {
                                    repository.uploadAvatar(
                                        bytes = photo.bytes,
                                        fileName = photo.fileName,
                                        contentType = photo.contentType,
                                    )
                                    changed = true
                                    profileRepository.getProfile()
                                }
                            } catch (exception: CancellationException) {
                                throw exception
                            } catch (exception: Exception) {
                                uploadError = exception.localizedMessage()
                            } finally {
                                isUploading = false
                            }
                        }
                    }
                }

                is EditProfileEvent.Edit -> if (profile != null) {
                    profile?.let { current ->
                        val value = when (event.field) {
                            ProfileField.Name -> current.name
                            ProfileField.Username -> current.username.orEmpty()
                            ProfileField.Phone -> current.phoneNumber.orEmpty()
                            ProfileField.About -> current.bio.orEmpty()
                            ProfileField.Password -> ""
                        }

                        fieldNavigator.goTo(
                            UpdateProfileFieldScreen(
                                field = event.field,
                                value = value
                            )
                        )
                    }
                }
            }
        }
    }
}


@Inject
class EditProfilePresenterFactory(
    private val presenter: (Navigator) -> EditProfilePresenter,
) : Presenter.Factory {
    override fun create(
        screen: Screen,
        navigator: Navigator,
        context: CircuitContext
    ): Presenter<*>? =
        if (screen is EditProfileScreen) presenter(navigator) else null
}
