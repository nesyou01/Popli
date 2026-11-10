package com.nesyou.popli.ui.profile.edit

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.about_you
import com.nesyou.popli.resources.account
import com.nesyou.popli.resources.edit_profile
import com.nesyou.popli.resources.full_name
import com.nesyou.popli.resources.ic_document
import com.nesyou.popli.resources.ic_hash
import com.nesyou.popli.resources.ic_lock
import com.nesyou.popli.resources.ic_phone
import com.nesyou.popli.resources.ic_profile
import com.nesyou.popli.resources.password_label
import com.nesyou.popli.resources.personal_information
import com.nesyou.popli.resources.phone_number
import com.nesyou.popli.resources.username
import com.nesyou.popli.ui.common.components.ErrorState
import com.nesyou.popli.ui.common.media.rememberImagePicker
import com.nesyou.popli.ui.core.components.BackIconButton
import com.nesyou.popli.ui.core.theme.SCREEN_CONTENT_PADDING
import com.nesyou.popli.ui.navigation.EditProfileScreen
import com.nesyou.popli.ui.navigation.ProfileField
import com.nesyou.popli.ui.profile.components.EditProfileAvatar
import com.nesyou.popli.ui.profile.components.EditProfileRow
import com.nesyou.popli.ui.profile.components.EditProfileSection
import com.nesyou.popli.ui.profile.components.EditProfileSkeleton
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
            NavigationBackHandler(
                state = rememberNavigationEventState(NavigationEventInfo.None),
                onBackCompleted = { state.eventSink(EditProfileEvent.Back) },
            )
            var isReadingPhoto by remember { mutableStateOf(false) }
            val pickImage = rememberImagePicker(
                maxItems = 1,
                onResult = { photos ->
                    photos.firstOrNull()
                        ?.let { state.eventSink(EditProfileEvent.PhotoSelected(it)) }
                },
                onError = { state.eventSink(EditProfileEvent.PhotoReadFailed) },
                onLoading = { isReadingPhoto = it },
            )
            EditProfileUi(
                state = state,
                modifier = modifier,
                onChangePhoto = pickImage,
                isReadingPhoto = isReadingPhoto,
            )
        } else null
}

@Composable
internal fun EditProfileUi(
    state: EditProfileState,
    modifier: Modifier = Modifier,
    onChangePhoto: () -> Unit = {},
    isReadingPhoto: Boolean = false,
) {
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
            if (state.isLoading && state.user == null) {
                EditProfileSkeleton()
                return@Column
            }

            if (state.loadError != null) {
                ErrorState(
                    onRetry = { state.eventSink(EditProfileEvent.Retry) },
                )
                return@Column
            }

            val user = state.user ?: return@Column
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 15.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                EditProfileAvatar(
                    name = user.name,
                    avatarUrl = user.avatarUrl,
                    onChangePhoto = onChangePhoto,
                    enabled = !state.isUploading && !isReadingPhoto,
                    isLoading = state.isUploading || isReadingPhoto,
                )
            }

            state.photoError?.let {
                Text(text = stringResource(it), color = MaterialTheme.colorScheme.error)
            }
            state.uploadError?.let {
                Text(text = it, color = MaterialTheme.colorScheme.error)
            }
            EditProfileSection(
                title = Res.string.personal_information,
            ) {
                EditProfileRow(
                    title = Res.string.full_name,
                    value = user.name,
                    icon = Res.drawable.ic_profile,
                    onClick = { state.eventSink(EditProfileEvent.Edit(field = ProfileField.Name)) },
                )
                EditProfileRow(
                    title = Res.string.phone_number,
                    value = user.phoneNumber.orEmpty(),
                    icon = Res.drawable.ic_phone,
                    onClick = { state.eventSink(EditProfileEvent.Edit(field = ProfileField.Phone)) },
                )
                EditProfileRow(
                    title = Res.string.about_you,
                    value = user.bio.orEmpty(),
                    icon = Res.drawable.ic_document,
                    onClick = { state.eventSink(EditProfileEvent.Edit(field = ProfileField.About)) },
                    showDivider = false,
                )
            }
            EditProfileSection(
                title = Res.string.account
            ) {
                EditProfileRow(
                    title = Res.string.username,
                    value = "@${user.username.orEmpty()}",
                    icon = Res.drawable.ic_hash,
                    onClick = { state.eventSink(EditProfileEvent.Edit(field = ProfileField.Username)) },
                )
                EditProfileRow(
                    title = Res.string.password_label,
                    value = "••••••••",
                    icon = Res.drawable.ic_lock,
                    onClick = { state.eventSink(EditProfileEvent.Edit(field = ProfileField.Password)) },
                    showDivider = false,
                )
            }
        }
    }
}
