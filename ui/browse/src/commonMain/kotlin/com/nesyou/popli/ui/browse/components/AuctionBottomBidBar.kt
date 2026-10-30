package com.nesyou.popli.ui.browse.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.favorite
import com.nesyou.popli.resources.ic_heart
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun DetailBottomActionBar(
    actionLabel: StringResource,
    actionEnabled: Boolean = true,
    favorite: Boolean,
    favoriteEnabled: Boolean,
    onAction: () -> Unit,
    onFavorite: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(modifier = modifier, shadowElevation = 3.dp) {
        Row(
            modifier = Modifier.navigationBarsPadding().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(modifier = Modifier.weight(1f)) {
                DetailBidButton(onClick = onAction, enabled = actionEnabled) {
                    Text(text = stringResource(actionLabel))
                }
            }
            IconToggleButton(
                checked = favorite,
                enabled = favoriteEnabled,
                onCheckedChange = { onFavorite() },
                modifier =
                    Modifier.size(56.dp)
                        .clip(MaterialTheme.shapes.small)
                        .background(MaterialTheme.colorScheme.surfaceContainerLow)
                        .border(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.outlineVariant,
                            shape = MaterialTheme.shapes.small,
                        ),
            ) {
                DetailIcon(
                    resource = Res.drawable.ic_heart,
                    description = stringResource(Res.string.favorite),
                )
            }
        }
    }
}
