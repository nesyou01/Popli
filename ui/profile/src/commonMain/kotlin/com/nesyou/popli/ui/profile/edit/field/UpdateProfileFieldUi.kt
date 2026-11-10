package com.nesyou.popli.ui.profile.edit.field

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.about_you
import com.nesyou.popli.resources.full_name
import com.nesyou.popli.resources.ic_document
import com.nesyou.popli.resources.ic_hash
import com.nesyou.popli.resources.ic_lock
import com.nesyou.popli.resources.ic_phone
import com.nesyou.popli.resources.ic_profile
import com.nesyou.popli.resources.password_label
import com.nesyou.popli.resources.phone_number
import com.nesyou.popli.resources.save_changes
import com.nesyou.popli.resources.update_field_description
import com.nesyou.popli.resources.update_field_title
import com.nesyou.popli.resources.username
import com.nesyou.popli.ui.common.components.FieldError
import com.nesyou.popli.ui.core.components.AppButton
import com.nesyou.popli.ui.core.components.AppTextField
import com.nesyou.popli.ui.core.components.BackIconButton
import com.nesyou.popli.ui.core.theme.SCREEN_CONTENT_PADDING
import com.nesyou.popli.ui.navigation.ProfileField
import com.nesyou.popli.ui.navigation.UpdateProfileFieldScreen
import com.nesyou.popli.ui.profile.components.PasswordChangeFields
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.screen.Screen
import com.slack.circuit.runtime.ui.Ui
import com.slack.circuit.runtime.ui.ui
import me.tatarka.inject.annotations.Inject
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Inject
class UpdateProfileFieldUiFactory : Ui.Factory {
    override fun create(screen: Screen, context: CircuitContext): Ui<*>? =
        if (screen is UpdateProfileFieldScreen) ui<UpdateProfileFieldState> { state, modifier ->
            NavigationBackHandler(
                state = rememberNavigationEventState(NavigationEventInfo.None),
                onBackCompleted = { state.eventSink(UpdateProfileFieldEvent.Back) },
            )
            UpdateProfileFieldUi(state = state, modifier = modifier)
        } else null
}

@Composable
internal fun UpdateProfileFieldUi(state: UpdateProfileFieldState, modifier: Modifier = Modifier) {
    val label = when (state.field) {
        ProfileField.Name -> Res.string.full_name
        ProfileField.Username -> Res.string.username
        ProfileField.Phone -> Res.string.phone_number
        ProfileField.About -> Res.string.about_you
        ProfileField.Password -> Res.string.password_label
    }
    val icon = when (state.field) {
        ProfileField.Name -> Res.drawable.ic_profile
        ProfileField.Username -> Res.drawable.ic_hash
        ProfileField.Phone -> Res.drawable.ic_phone
        ProfileField.About -> Res.drawable.ic_document
        ProfileField.Password -> Res.drawable.ic_lock
    }

    Scaffold(
        modifier = modifier.imePadding(),
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        stringResource(
                            Res.string.update_field_title,
                            stringResource(label)
                        )
                    )
                },
                navigationIcon = {
                    BackIconButton(
                        onClick = { state.eventSink(UpdateProfileFieldEvent.Back) }
                    )
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).fillMaxSize().padding(SCREEN_CONTENT_PADDING),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            Column(
                modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                Text(
                    text = stringResource(Res.string.update_field_description),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                if (state.field == ProfileField.Password) {
                    PasswordChangeFields(state = state)
                } else {
                    AppTextField(
                        value = state.value,
                        onValueChange = { state.eventSink(UpdateProfileFieldEvent.ValueChanged(it)) },
                        label = label,
                        hint = label,
                        leadingIcon = {
                            Icon(painter = painterResource(icon), contentDescription = null)
                        },
                        multiline = state.field == ProfileField.About,
                        withHeight = false,
                        isError = state.validation.value?.isValid == false,
                        supportingContent = {
                            FieldError(
                                validationResult = state.validation.value
                            )
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = when (state.field) {
                                ProfileField.Phone -> KeyboardType.Phone
                                else -> KeyboardType.Text
                            },
                        ),
                    )
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                state.error?.let {
                    Text(text = it, color = MaterialTheme.colorScheme.error)
                }
                AppButton(
                    onClick = { state.eventSink(UpdateProfileFieldEvent.Save) },
                    enabled = !state.isSaving,
                ) {
                    Text(stringResource(Res.string.save_changes))
                }
            }
        }
    }
}
