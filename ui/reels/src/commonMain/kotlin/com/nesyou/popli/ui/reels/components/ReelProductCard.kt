package com.nesyou.popli.ui.reels.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.current_bid
import com.nesyou.popli.resources.view_product
import com.nesyou.popli.ui.core.components.AsyncImage
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ReelProductCard(
    title: String,
    imageUrl: String?, price: String, status: String
) {
    val colors = MaterialTheme.colorScheme

    Surface(
        shape = MaterialTheme.shapes.small,
        color = colors.surface.copy(0.05F),
        contentColor = LocalContentColor.current,
        border = BorderStroke(width = 1.dp, color = colors.surface.copy(alpha = .35f)),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            AsyncImage(
                model = imageUrl,
                modifier = Modifier
                    .height(70.dp)
                    .aspectRatio(1.3F)
                    .clip(MaterialTheme.shapes.extraSmall)
            )

            Column(
                modifier = Modifier
                    .weight(1f)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 2,
                    overflow = TextOverflow.MiddleEllipsis
                )

                Text(
                    text = stringResource(Res.string.current_bid),
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(vertical = 4.dp),
                    color = LocalContentColor.current.copy(0.8F)
                )

                Text(
                    text = price,
                    style = MaterialTheme.typography.labelMedium
                )
            }

            Button(
                onClick = {},
                shape = MaterialTheme.shapes.extraSmall,
                contentPadding = PaddingValues(16.dp, 12.dp),
                modifier = Modifier.padding(end = 5.dp)
            ) {
                Text(
                    stringResource(Res.string.view_product),
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
    }
}
