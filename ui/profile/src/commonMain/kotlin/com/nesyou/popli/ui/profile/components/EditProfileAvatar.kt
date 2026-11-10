package com.nesyou.popli.ui.profile.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.change_photo
import com.nesyou.popli.resources.ic_camera
import com.nesyou.popli.ui.core.components.AsyncImage
import com.nesyou.popli.ui.core.components.SkeletonBlock
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun EditProfileAvatar(
    name: String,
    avatarUrl: String?,
    onChangePhoto: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
) {
    var isImageLoading by remember(avatarUrl) { mutableStateOf(!avatarUrl.isNullOrBlank()) }

    Box(modifier = modifier) {
        Surface(
            modifier = Modifier.size(120.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ) {
            Box(contentAlignment = Alignment.Center) {
                if (!avatarUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = avatarUrl,
                        modifier = Modifier.size(120.dp),
                        onLoadingStateChanged = { isImageLoading = it },
                    )
                } else {
                    Text(
                        text = name.split(" ").filter { it.isNotBlank() }.take(2)
                            .joinToString("") { it.take(1).uppercase() },
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                    )
                }
                if (isLoading || isImageLoading) {
                    SkeletonBlock(modifier = Modifier.size(120.dp), shape = CircleShape)
                }
            }
        }
        FilledIconButton(
            onClick = onChangePhoto,
            enabled = enabled,
            modifier = Modifier.align(Alignment.BottomEnd).size(40.dp),
        ) {
            Icon(
                painter = painterResource(Res.drawable.ic_camera),
                contentDescription = stringResource(Res.string.change_photo),
                modifier = Modifier.size(20.dp),
            )
        }
    }
}
