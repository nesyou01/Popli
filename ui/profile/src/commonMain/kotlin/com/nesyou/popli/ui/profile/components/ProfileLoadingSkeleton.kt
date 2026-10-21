package com.nesyou.popli.ui.profile.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import com.nesyou.popli.ui.core.components.SkeletonBlock

internal fun LazyListScope.profileHeaderLoadingSkeleton() {
    item(
        key = "loadingProfileHeader",
        contentType = "loadingProfileHeader",
    ) {
        ProfileHeaderSkeleton()
    }

    item(
        key = "loadingProfileStats",
        contentType = "loadingProfileStats",
    ) {
        ProfileStatsSkeleton()
    }
}

@Composable
private fun ProfileHeaderSkeleton() {
    Row(
        modifier = Modifier.clearAndSetSemantics {},
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SkeletonBlock(modifier = Modifier.size(86.dp), shape = CircleShape)
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SkeletonBlock(Modifier.fillMaxWidth(0.7f).height(20.dp))
            SkeletonBlock(Modifier.fillMaxWidth(0.4f).height(14.dp))
            SkeletonBlock(Modifier.fillMaxWidth(0.65f).height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SkeletonBlock(Modifier.weight(1f).height(24.dp))
                SkeletonBlock(Modifier.weight(1f).height(24.dp))
            }
        }
    }
}

@Composable
private fun ProfileStatsSkeleton() {
    Surface(
        modifier = Modifier.clearAndSetSemantics {},
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = MaterialTheme.shapes.medium,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            repeat(4) { index ->
                if (index != 0) {
                    VerticalDivider(Modifier.height(40.dp))
                }
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SkeletonBlock(Modifier.size(22.dp))
                    SkeletonBlock(Modifier.fillMaxWidth(0.4f).height(20.dp))
                    SkeletonBlock(Modifier.fillMaxWidth(0.75f).height(12.dp))
                }
            }
        }
    }
}
