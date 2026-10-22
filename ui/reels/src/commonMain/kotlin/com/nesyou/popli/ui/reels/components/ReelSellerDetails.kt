package com.nesyou.popli.ui.reels.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.follow
import com.nesyou.popli.resources.followed
import com.nesyou.popli.resources.ic_check_circle
import com.nesyou.popli.resources.sample_reel_caption
import com.nesyou.popli.resources.sample_reel_tags
import com.nesyou.popli.resources.sample_reel_title
import com.nesyou.popli.resources.sample_seller
import com.nesyou.popli.resources.verified
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ReelSellerDetails(followed: Boolean, onFollow: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(stringResource(Res.string.sample_seller), style = MaterialTheme.typography.titleSmall)
            Icon(painterResource(Res.drawable.ic_check_circle), stringResource(Res.string.verified), tint = colors.primary, modifier = Modifier.size(18.dp))
            OutlinedButton(
                onClick = onFollow,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                border = BorderStroke(1.dp, colors.surface.copy(alpha = .7f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.surface),
                modifier = Modifier.height(32.dp)
            ) { Text(stringResource(if (followed) Res.string.followed else Res.string.follow)) }
        }
        Text(stringResource(Res.string.sample_reel_title), style = MaterialTheme.typography.titleSmall)
        Text(stringResource(Res.string.sample_reel_caption), style = MaterialTheme.typography.bodySmall)
        Surface(color = colors.surface.copy(alpha = .14f), contentColor = colors.surface, shape = CircleShape) {
            Text(stringResource(Res.string.sample_reel_tags), style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp))
        }
    }
}
