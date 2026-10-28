package com.nesyou.popli.ui.activity.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nesyou.popli.domain.notifications.models.Notification
import com.nesyou.popli.domain.notifications.models.NotificationCategory
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.ic_chevron_right
import com.nesyou.popli.resources.ic_gavel
import com.nesyou.popli.resources.ic_message_circle
import com.nesyou.popli.resources.ic_notification
import com.nesyou.popli.ui.common.utils.formatRelativeDate
import com.nesyou.popli.ui.core.components.AsyncImage
import org.jetbrains.compose.resources.painterResource

@Composable
internal fun NotificationRow(item: Notification, unread: Boolean, onClick: () -> Unit) {
    val icon = when (item.category) {
        NotificationCategory.Bids -> Res.drawable.ic_gavel
        NotificationCategory.Messages -> Res.drawable.ic_message_circle
        else -> Res.drawable.ic_notification
    }
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (unread) colors.primaryContainer.copy(alpha = .7f) else colors.surface,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Box(modifier = Modifier.size(62.dp)) {
                Surface(
                    modifier = Modifier.size(54.dp),
                    shape = if (item.category == NotificationCategory.Messages) CircleShape else RoundedCornerShape(9.dp),
                    color = colors.surfaceContainerLow,
                ) {
                    if (item.imageUrl != null) {
                        AsyncImage(model = item.imageUrl, modifier = Modifier.fillMaxSize())
                    } else {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(painter = painterResource(icon), contentDescription = null, tint = colors.primary, modifier = Modifier.size(30.dp))
                        }
                    }
                }
                if (item.imageUrl != null) {
                    Surface(
                        modifier = Modifier.size(25.dp).align(Alignment.BottomEnd),
                        shape = CircleShape,
                        color = colors.primary,
                        border = androidx.compose.foundation.BorderStroke(width = 2.dp, color = colors.surface),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(painter = painterResource(icon), contentDescription = null, tint = colors.onPrimary, modifier = Modifier.size(14.dp))
                        }
                    }
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(text = item.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                    Text(text = formatRelativeDate(item.createdAt), style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = item.body.orEmpty(), style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant, modifier = Modifier.weight(1f))
                    if (unread) {
                        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(colors.primary))
                    } else {
                        Icon(painter = painterResource(Res.drawable.ic_chevron_right), contentDescription = null, tint = colors.onSurfaceVariant, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}
