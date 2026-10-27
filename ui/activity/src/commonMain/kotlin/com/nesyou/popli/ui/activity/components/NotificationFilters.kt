package com.nesyou.popli.ui.activity.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.all_categories
import com.nesyou.popli.resources.bids
import com.nesyou.popli.resources.ic_gavel
import com.nesyou.popli.resources.ic_message_circle
import com.nesyou.popli.resources.ic_notification
import com.nesyou.popli.resources.messages
import com.nesyou.popli.resources.system
import com.nesyou.popli.ui.activity.notifications.NotificationCategory
import com.nesyou.popli.ui.activity.notifications.sampleNotifications
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun NotificationFilters(
    selectedCategory: NotificationCategory,
    onCategorySelected: (NotificationCategory) -> Unit,
) {
    val colors = MaterialTheme.colorScheme

    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        NotificationCategory.entries.forEach { category ->
            val selected = selectedCategory == category
            val label = when (category) {
                NotificationCategory.All -> Res.string.all_categories
                NotificationCategory.Bids -> Res.string.bids
                NotificationCategory.Messages -> Res.string.messages
                NotificationCategory.System -> Res.string.system
            }
            val count =
                sampleNotifications.count { category == NotificationCategory.All || it.category == category }

            Surface(
                onClick = { onCategorySelected(category) },
                shape = RoundedCornerShape(10.dp),
                color = if (selected) colors.primaryContainer else colors.surfaceContainerLow,
                contentColor = if (selected) colors.primary else colors.onSurfaceVariant,
                border = BorderStroke(
                    width = 1.dp,
                    color = if (selected) colors.primaryContainer else colors.outlineVariant
                ),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val icon = when (category) {
                        NotificationCategory.All -> null
                        NotificationCategory.Bids -> Res.drawable.ic_gavel
                        NotificationCategory.Messages -> Res.drawable.ic_message_circle
                        NotificationCategory.System -> Res.drawable.ic_notification
                    }
                    if (icon != null) Icon(
                        painter = painterResource(icon),
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )

                    Text(
                        text = stringResource(label),
                        style = MaterialTheme.typography.labelMedium
                    )

                    Surface(
                        shape = CircleShape,
                        color = if (selected) colors.primary else colors.surfaceContainerHighest
                    ) {
                        Text(
                            text = count.toString(),
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }
        }
    }
}
