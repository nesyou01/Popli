package com.nesyou.popli.ui.profile.edit.field

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import com.nesyou.popli.domain.user.repositories.EditProfileRepository
import com.nesyou.popli.domain.user.repositories.ProfileRepository
import com.nesyou.popli.ui.common.utils.localizedMessage
import com.nesyou.popli.ui.core.utils.currentLoadingManager
import com.nesyou.popli.ui.navigation.ProfileField
import com.nesyou.popli.ui.navigation.ProfileFieldResult
import com.nesyou.popli.ui.navigation.UpdateProfileFieldScreen
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.Navigator
import com.slack.circuit.runtime.presenter.Presenter
import com.slack.circuit.runtime.screen.Screen
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import me.tatarka.inject.annotations.Assisted
import me.tatarka.inject.annotations.Inject

@Inject
class UpdateProfileFieldPresenter(
    private val repository: EditProfileRepository,
    private val profileRepository: ProfileRepository,
    @Assisted private val navigator: Navigator,
    @Assisted private val screen: UpdateProfileFieldScreen,
) : Presenter<UpdateProfileFieldState> {

    @Composable
    override fun present(): UpdateProfileFieldState {
        val isPassword = screen.field == ProfileField.Password
        var value by if (isPassword) {
            remember { mutableStateOf("") }
        } else {
            rememberSaveable { mutableStateOf(screen.value) }
        }
        var oldPassword by remember { mutableStateOf("") }
        var confirmation by remember { mutableStateOf("") }
        var validation by remember { mutableStateOf(UpdateProfileFieldValidation()) }
        var isSaving by remember { mutableStateOf(false) }
        var error by remember { mutableStateOf<String?>(null) }
        val scope = rememberCoroutineScope()
        val loadingManager = currentLoadingManager

        return UpdateProfileFieldState(
            field = screen.field,
            value = value,
            oldPassword = oldPassword,
            confirmation = confirmation,
            validation = validation,
            isSaving = isSaving,
            error = error,
        ) { event ->
            if (isSaving) return@UpdateProfileFieldState
            when (event) {
                UpdateProfileFieldEvent.Back -> navigator.pop()
                UpdateProfileFieldEvent.Save -> {
                    validation = UpdateProfileFieldValidator.validate(
                        field = screen.field,
                        value = value,
                        oldPassword = oldPassword,
                        confirmation = confirmation,
                    )
                    val canSave = validation.isValid && (isPassword || value != screen.value)

                    if (canSave) {
                        isSaving = true
                        error = null
                        val submittedValue = value
                        val submittedOldPassword = oldPassword
                        val submittedConfirmation = confirmation
                        scope.launch {
                            try {
                                loadingManager.withLoading {
                                    val updated = when (screen.field) {
                                        ProfileField.Name -> repository.updateProfile(name = submittedValue).name
                                        ProfileField.Username -> repository.updateProfile(username = submittedValue).username.orEmpty()
                                        ProfileField.Phone, ProfileField.About -> {
                                            val profile = requireNotNull(profileRepository.getStoredProfile())
                                            val updatedProfile = repository.updateProfile(
                                                phoneNumber = if (screen.field == ProfileField.Phone) submittedValue.ifBlank { null } else profile.phoneNumber,
                                                bio = if (screen.field == ProfileField.About) submittedValue.ifBlank { null } else profile.bio,
                                            )
                                            if (screen.field == ProfileField.Phone) updatedProfile.phoneNumber.orEmpty() else updatedProfile.bio.orEmpty()
                                        }

                                        ProfileField.Password -> {
                                            repository.updatePassword(
                                                currentPassword = submittedOldPassword,
                                                password = submittedValue,
                                                passwordConfirmation = submittedConfirmation,
                                            )
                                            ""
                                        }
                                    }
                                    navigator.pop(
                                        ProfileFieldResult(
                                            field = screen.field,
                                            value = updated
                                        )
                                    )
                                }
                            } catch (exception: CancellationException) {
                                throw exception
                            } catch (exception: Exception) {
                                error = exception.localizedMessage()
                            } finally {
                                isSaving = false
                            }
                        }
                    }
                }

                is UpdateProfileFieldEvent.ValueChanged -> Snapshot.withMutableSnapshot {
                    error = null
                    value = event.value
                    validation = validation.copy(value = null, confirmation = null)
                }

                is UpdateProfileFieldEvent.OldPasswordChanged -> Snapshot.withMutableSnapshot {
                    error = null
                    oldPassword = event.value
                    validation = validation.copy(oldPassword = null)
                }

                is UpdateProfileFieldEvent.ConfirmationChanged -> Snapshot.withMutableSnapshot {
                    error = null
                    confirmation = event.value
                    validation = validation.copy(confirmation = null)
                }
            }
        }
    }
}

@Inject
class UpdateProfileFieldPresenterFactory(
    private val presenter: (Navigator, UpdateProfileFieldScreen) -> UpdateProfileFieldPresenter,
) : Presenter.Factory {
    override fun create(
        screen: Screen,
        navigator: Navigator,
        context: CircuitContext
    ): Presenter<*>? =
        if (screen is UpdateProfileFieldScreen) presenter(navigator, screen) else null
}
