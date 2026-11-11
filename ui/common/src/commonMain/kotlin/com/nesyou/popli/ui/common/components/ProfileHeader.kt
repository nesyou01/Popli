package com.nesyou.popli.ui.common.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nesyou.popli.domain.user.models.Profile
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.change_photo
import com.nesyou.popli.resources.ic_camera
import com.nesyou.popli.resources.ic_check_circle
import com.nesyou.popli.resources.ic_tag
import com.nesyou.popli.resources.no_ratings
import com.nesyou.popli.resources.photo_preview
import com.nesyou.popli.resources.review_count
import com.nesyou.popli.resources.top_seller
import com.nesyou.popli.resources.verified_user
import com.nesyou.popli.ui.core.components.AsyncImage
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun ProfileHeader(
    profile: Profile,
    onChangePhoto: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box {
            AsyncImage(
                model = profile.user.avatarUrl,
                contentDescription = stringResource(Res.string.photo_preview),
                modifier = Modifier
                    .size(86.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceContainerLow),
            )

            FilledIconButton(
                onClick = onChangePhoto,
                modifier = Modifier
                    .border(1.dp, MaterialTheme.colorScheme.surface, CircleShape)
                    .size(30.dp)
                    .align(Alignment.BottomEnd)
            ) {
                IconLabel(
                    icon = Res.drawable.ic_camera,
                    label = Res.string.change_photo,
                    size = 15.dp
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f),
        ) {
            Text(
                text = profile.user.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = profile.user.username?.let { "@$it" }.orEmpty(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(vertical = 4.dp)
            ) {
                Text(
                    text = "★",
                    color = MaterialTheme.colorScheme.secondary,
                    style = MaterialTheme.typography.bodyMedium
                )

                Text(
                    text = profile.rating?.toString() ?: stringResource(Res.string.no_ratings),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = 5.dp, end = 4.dp)
                )

                Text(
                    text = stringResource(Res.string.review_count, profile.reviewCount),
                    style = MaterialTheme.typography.labelSmall
                )
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                if (profile.isVerified) ProfileBadge(
                    label = Res.string.verified_user,
                    icon = Res.drawable.ic_check_circle
                )

                if (profile.isTopSeller) ProfileBadge(
                    label = Res.string.top_seller,
                    icon = Res.drawable.ic_tag,
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                )
            }
        }
    }
}

@Composable
private fun ProfileBadge(
    label: StringResource,
    icon: DrawableResource,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer
) {
    Surface(
        color = containerColor,
        shape = MaterialTheme.shapes.extraSmall
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            IconLabel(
                icon = icon,
                label = label,
                size = 14.dp
            )

            Text(
                text = stringResource(label),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
