package com.nesyou.popli.ui.activity.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import com.nesyou.popli.ui.core.components.SkeletonBlock

internal fun LazyListScope.notificationsLoadingSkeleton(initialLoading: Boolean) {
    if (initialLoading) {
        repeat(2) { group ->
            item(
                key = "loadingNotificationHeader:$group",
                contentType = "loadingNotificationHeader",
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth()
                        .padding(top = 16.dp, bottom = 6.dp)
                        .clearAndSetSemantics {},
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    SkeletonBlock(modifier = Modifier.width(100.dp).height(20.dp))
                    if (group == 0) {
                        SkeletonBlock(modifier = Modifier.width(90.dp).height(16.dp))
                    }
                }
            }
            items(
                count = 3,
                key = { "loadingNotification:$group:$it" },
                contentType = { "loadingNotification" },
            ) { index ->
                NotificationRowSkeleton(avatar = index == 2)
            }
        }
    } else {
        items(
            count = 2,
            key = { "loadingMoreNotifications:$it" },
            contentType = { "loadingNotification" },
        ) {
            NotificationRowSkeleton()
        }
    }
}

@Composable
private fun NotificationRowSkeleton(avatar: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 12.dp)
            .clearAndSetSemantics {},
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Box(modifier = Modifier.size(62.dp)) {
            SkeletonBlock(
                modifier = Modifier.size(54.dp),
                shape = if (avatar) CircleShape else MaterialTheme.shapes.small,
            )
            SkeletonBlock(
                modifier = Modifier.size(25.dp).align(Alignment.BottomEnd),
                shape = CircleShape,
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SkeletonBlock(modifier = Modifier.weight(1f).height(16.dp))
                SkeletonBlock(modifier = Modifier.width(34.dp).height(12.dp))
            }
            SkeletonBlock(modifier = Modifier.fillMaxWidth(.9f).height(12.dp))
            SkeletonBlock(modifier = Modifier.fillMaxWidth(.6f).height(12.dp))
        }
    }
}
