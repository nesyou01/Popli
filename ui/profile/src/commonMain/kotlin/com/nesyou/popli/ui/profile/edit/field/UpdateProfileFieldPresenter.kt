package com.nesyou.popli.ui.profile.edit.field

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import com.nesyou.popli.ui.navigation.ProfileField
import com.nesyou.popli.ui.navigation.ProfileFieldResult
import com.nesyou.popli.ui.navigation.UpdateProfileFieldScreen
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.Navigator
import com.slack.circuit.runtime.presenter.Presenter
import com.slack.circuit.runtime.screen.Screen
import me.tatarka.inject.annotations.Assisted
import me.tatarka.inject.annotations.Inject

@Inject
class UpdateProfileFieldPresenter(
    @Assisted private val navigator: Navigator,
    @Assisted private val screen: UpdateProfileFieldScreen,
) : Presenter<UpdateProfileFieldState> {
    @Composable
    override fun present(): UpdateProfileFieldState {
        val isPassword = screen.field == ProfileField.Password
        var value by rememberSaveable { mutableStateOf(if (isPassword) "" else screen.value) }
        var oldPassword by rememberSaveable { mutableStateOf("") }
        var confirmation by rememberSaveable { mutableStateOf("") }
        var validation by remember(screen) { mutableStateOf(UpdateProfileFieldValidation()) }


        return UpdateProfileFieldState(
            field = screen.field,
            value = value,
            oldPassword = oldPassword,
            confirmation = confirmation,
            validation = validation,
        ) { event ->
            when (event) {
                UpdateProfileFieldEvent.Back -> navigator.pop()
                UpdateProfileFieldEvent.Save -> {
                    validation = UpdateProfileFieldValidator.validate(
                        field = screen.field,
                        value = value,
                        oldPassword = oldPassword,
                        confirmation = confirmation,
                        currentPassword = screen.value,
                    )
                    val canSave = validation.isValid && (isPassword || value != screen.value)

                    if (canSave) {
                        navigator.pop(
                            ProfileFieldResult(
                                field = screen.field,
                                value = value
                            )
                        )
                    }
                }

                is UpdateProfileFieldEvent.ValueChanged -> Snapshot.withMutableSnapshot {
                    value = event.value
                    validation = validation.copy(value = null, confirmation = null)
                }

                is UpdateProfileFieldEvent.OldPasswordChanged -> Snapshot.withMutableSnapshot {
                    oldPassword = event.value
                    validation = validation.copy(oldPassword = null)
                }

                is UpdateProfileFieldEvent.ConfirmationChanged -> Snapshot.withMutableSnapshot {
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
