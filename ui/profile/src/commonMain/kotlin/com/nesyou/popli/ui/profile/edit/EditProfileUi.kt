package com.nesyou.popli.ui.profile.edit

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.about_you
import com.nesyou.popli.resources.account
import com.nesyou.popli.resources.edit_profile
import com.nesyou.popli.resources.email_label
import com.nesyou.popli.resources.full_name
import com.nesyou.popli.resources.ic_document
import com.nesyou.popli.resources.ic_email
import com.nesyou.popli.resources.ic_hash
import com.nesyou.popli.resources.ic_lock
import com.nesyou.popli.resources.ic_phone
import com.nesyou.popli.resources.ic_profile
import com.nesyou.popli.resources.password_label
import com.nesyou.popli.resources.personal_information
import com.nesyou.popli.resources.phone_number
import com.nesyou.popli.resources.username
import com.nesyou.popli.ui.core.components.BackIconButton
import com.nesyou.popli.ui.core.theme.SCREEN_CONTENT_PADDING
import com.nesyou.popli.ui.navigation.EditProfileScreen
import com.nesyou.popli.ui.profile.components.EditProfileAvatar
import com.nesyou.popli.ui.profile.components.EditProfileRow
import com.nesyou.popli.ui.profile.components.EditProfileSection
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.screen.Screen
import com.slack.circuit.runtime.ui.Ui
import com.slack.circuit.runtime.ui.ui
import me.tatarka.inject.annotations.Inject
import org.jetbrains.compose.resources.stringResource

@Inject
class EditProfileUiFactory : Ui.Factory {
    override fun create(screen: Screen, context: CircuitContext): Ui<*>? =
        if (screen is EditProfileScreen) ui<EditProfileState> { state, modifier ->
            EditProfileUi(state = state, modifier = modifier)
        } else null
}

@Composable
internal fun EditProfileUi(state: EditProfileState, modifier: Modifier = Modifier) {
    var editing by rememberSaveable { mutableStateOf<ProfileField?>(null) }
    var draft by rememberSaveable { mutableStateOf("") }
    fun edit(field: ProfileField, value: String) {
        draft = value
        editing = field
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(stringResource(Res.string.edit_profile)) },
                navigationIcon = { BackIconButton(onClick = { state.eventSink(EditProfileEvent.Back) }) },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(SCREEN_CONTENT_PADDING),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 15.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                EditProfileAvatar(
                    name = state.name,
                    alternate = state.alternateAvatar,
                    onChangePhoto = { state.eventSink(EditProfileEvent.ChangePhoto) },
                )
            }

            EditProfileSection(
                title = Res.string.personal_information,
            ) {
                EditProfileRow(
                    title = Res.string.full_name,
                    value = state.name,
                    icon = Res.drawable.ic_profile,
                    onClick = { edit(ProfileField.Name, state.name) },
                )
                EditProfileRow(
                    title = Res.string.username,
                    value = "@${state.username}",
                    icon = Res.drawable.ic_hash,
                    onClick = { edit(ProfileField.Username, state.username) },
                )
                EditProfileRow(
                    title = Res.string.phone_number,
                    value = state.phone,
                    icon = Res.drawable.ic_phone,
                    onClick = { edit(ProfileField.Phone, state.phone) },
                )
                EditProfileRow(
                    title = Res.string.about_you,
                    value = state.about,
                    icon = Res.drawable.ic_document,
                    onClick = { edit(ProfileField.About, state.about) },
                    showDivider = false,
                )
            }
            EditProfileSection(
                title = Res.string.account
            ) {
                EditProfileRow(
                    title = Res.string.email_label,
                    value = state.email,
                    icon = Res.drawable.ic_email,
                    onClick = { edit(ProfileField.Email, state.email) },
                )
                EditProfileRow(
                    title = Res.string.password_label,
                    value = "••••••••",
                    icon = Res.drawable.ic_lock,
                    onClick = { edit(ProfileField.Password, state.password) },
                    showDivider = false,
                )
            }
        }
    }
}
