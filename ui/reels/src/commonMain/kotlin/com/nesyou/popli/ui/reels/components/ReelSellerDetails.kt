package com.nesyou.popli.ui.reels.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.nesyou.popli.domain.models.ImmutableList
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.ic_check_circle_filled
import com.nesyou.popli.resources.verified
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ReelSellerDetails(
    name: String,
    isVerified: Boolean,
    isFollowed: Boolean,
    caption: String,
    hashtags: ImmutableList<String>,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = name,
                style = MaterialTheme.typography.titleSmall
            )

            if (isVerified) {
                Icon(
                    painter = painterResource(Res.drawable.ic_check_circle_filled),
                    contentDescription = stringResource(Res.string.verified),
                    tint = Color.Unspecified,
                    modifier = Modifier.size(22.dp),
                )
            }
        }

        if (caption.isNotBlank()) {
            Text(
                text = caption,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 4,
            )
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            hashtags.forEach {
                Box(
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.scrim.copy(0.2F), CircleShape)
                ) {
                    Text(
                        text = "#$it",
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        modifier = Modifier.padding(14.dp, 8.dp)
                    )
                }
            }
        }
    }
}
