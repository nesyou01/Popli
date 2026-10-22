package com.nesyou.popli.ui.reels.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.sample_auction_time
import com.nesyou.popli.resources.sample_price
import com.nesyou.popli.resources.sample_product_color
import com.nesyou.popli.resources.sample_product_title
import com.nesyou.popli.resources.sneaker_reel
import com.nesyou.popli.resources.view_product
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ReelProductCard(onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        color = colors.surface.copy(alpha = .16f),
        contentColor = colors.surface,
        border = BorderStroke(1.dp, colors.surface.copy(alpha = .35f))
    ) {
        Row(modifier = Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Image(painterResource(Res.drawable.sneaker_reel), null, contentScale = ContentScale.Crop, modifier = Modifier.size(64.dp).clip(MaterialTheme.shapes.small))
            Column(modifier = Modifier.weight(1f)) {
                Text(stringResource(Res.string.sample_product_title), style = MaterialTheme.typography.labelLarge)
                Text(stringResource(Res.string.sample_product_color), style = MaterialTheme.typography.bodySmall)
                Text(stringResource(Res.string.sample_price), style = MaterialTheme.typography.titleSmall)
                Text(stringResource(Res.string.sample_auction_time), color = colors.tertiary, style = MaterialTheme.typography.labelSmall)
            }
            Button(onClick = onClick, shape = RoundedCornerShape(12.dp), contentPadding = PaddingValues(horizontal = 12.dp)) {
                Text(stringResource(Res.string.view_product), style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}
