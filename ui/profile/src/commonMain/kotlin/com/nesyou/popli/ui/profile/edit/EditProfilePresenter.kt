package com.nesyou.popli.ui.profile.edit

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.nesyou.popli.ui.navigation.EditProfileScreen
import com.nesyou.popli.ui.navigation.ProfileField
import com.nesyou.popli.ui.navigation.ProfileFieldResult
import com.nesyou.popli.ui.navigation.UpdateProfileFieldScreen
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.Navigator
import com.slack.circuit.runtime.presenter.Presenter
import com.slack.circuit.runtime.rememberAnsweringNavigator
import com.slack.circuit.runtime.screen.Screen
import me.tatarka.inject.annotations.Assisted
import me.tatarka.inject.annotations.Inject

@Inject
class EditProfilePresenter(
    @Assisted private val navigator: Navigator,
) : Presenter<EditProfileState> {
    @Composable
    override fun present(): EditProfileState {
        var name by rememberSaveable { mutableStateOf("Demo Buyer") }
        var username by rememberSaveable { mutableStateOf("popli_demo") }
        var phone by rememberSaveable { mutableStateOf("+212 6 12 34 56 78") }
        var about by rememberSaveable { mutableStateOf("Always on the lookout for something special.") }
        var password by rememberSaveable { mutableStateOf("demo1234") }
        var alternateAvatar by rememberSaveable { mutableStateOf(false) }
        var showSaved by rememberSaveable { mutableStateOf(false) }

        val fieldNavigator = rememberAnsweringNavigator<ProfileFieldResult>(navigator) { result ->
            when (result.field) {
                ProfileField.Name -> name = result.value
                ProfileField.Username -> username = result.value
                ProfileField.Phone -> phone = result.value
                ProfileField.About -> about = result.value
                ProfileField.Password -> password = result.value
            }
        }

        return EditProfileState(
            name = name,
            username = username,
            phone = phone,
            about = about,
            password = password,
            alternateAvatar = alternateAvatar,
            showSaved = showSaved,
        ) { event ->
            when (event) {
                EditProfileEvent.Back -> navigator.pop()
                EditProfileEvent.ChangePhoto -> alternateAvatar = !alternateAvatar
                EditProfileEvent.Save -> showSaved = true
                EditProfileEvent.DismissSaved -> showSaved = false
                is EditProfileEvent.Edit ->
                    fieldNavigator.goTo(
                        UpdateProfileFieldScreen(
                            field = event.field,
                            value = event.value
                        )
                    )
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
