package com.nesyou.popli.ui.common.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.ic_clock
import org.jetbrains.compose.resources.painterResource

@Composable
internal fun AuctionTimeBadge(endsAt: String, modifier: Modifier = Modifier) {
    val time = remainingTime(endsAt) ?: return
    val colors = MaterialTheme.colorScheme
    Surface(modifier = modifier, shape = CircleShape, color = colors.errorContainer) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                painter = painterResource(Res.drawable.ic_clock),
                contentDescription = null,
                modifier = Modifier.size(12.dp),
                tint = colors.tertiary,
            )
            Text(time, style = MaterialTheme.typography.labelSmall, color = colors.error)
        }
    }
}
