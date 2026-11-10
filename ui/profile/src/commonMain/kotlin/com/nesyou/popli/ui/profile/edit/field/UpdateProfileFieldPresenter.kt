package com.nesyou.popli.ui.profile.edit.field

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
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
        val canSave = if (isPassword) {
            oldPassword == screen.value && oldPassword.isNotBlank() && value.isNotBlank() &&
                value != screen.value && value == confirmation
        } else {
            value != screen.value && (screen.field == ProfileField.About || value.isNotBlank())
        }

        return UpdateProfileFieldState(
            field = screen.field,
            value = value,
            canSave = canSave,
            oldPassword = oldPassword,
            confirmation = confirmation,
            oldPasswordError = isPassword && oldPassword.isNotEmpty() && oldPassword != screen.value,
            confirmationError = isPassword && confirmation.isNotEmpty() && confirmation != value,
            unchangedPasswordError = isPassword && value.isNotEmpty() && value == screen.value,
        ) { event ->
            when (event) {
                UpdateProfileFieldEvent.Back -> navigator.pop()
                UpdateProfileFieldEvent.Save -> if (canSave) {
                    navigator.pop(ProfileFieldResult(field = screen.field, value = value))
                }
                is UpdateProfileFieldEvent.ValueChanged -> value = event.value
                is UpdateProfileFieldEvent.OldPasswordChanged -> oldPassword = event.value
                is UpdateProfileFieldEvent.ConfirmationChanged -> confirmation = event.value
            }
        }
    }
}

@Inject
class UpdateProfileFieldPresenterFactory(
    private val presenter: (Navigator, UpdateProfileFieldScreen) -> UpdateProfileFieldPresenter,
) : Presenter.Factory {
    override fun create(screen: Screen, navigator: Navigator, context: CircuitContext): Presenter<*>? =
        if (screen is UpdateProfileFieldScreen) presenter(navigator, screen) else null
}
