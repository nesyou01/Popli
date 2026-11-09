package com.nesyou.popli.ui.profile.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import com.nesyou.popli.ui.core.components.SkeletonBlock

@Composable
internal fun MyReviewCardSkeleton(modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier.fillMaxWidth().clearAndSetSemantics {},
        color = colors.surface,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(width = 1.dp, color = colors.primary.copy(alpha = 0.12f)),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SkeletonBlock(modifier = Modifier.size(64.dp), shape = MaterialTheme.shapes.small)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SkeletonBlock(modifier = Modifier.weight(1f).height(18.dp))
                        SkeletonBlock(
                            modifier = Modifier.size(width = 64.dp, height = 24.dp),
                            shape = MaterialTheme.shapes.extraLarge,
                        )
                    }
                    SkeletonBlock(modifier = Modifier.fillMaxWidth(0.55f).height(14.dp))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    repeat(5) { SkeletonBlock(modifier = Modifier.size(17.dp)) }
                }
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    SkeletonBlock(modifier = Modifier.fillMaxWidth().height(14.dp))
                    SkeletonBlock(modifier = Modifier.fillMaxWidth(0.75f).height(14.dp))
                }
            }
        }
    }
}

@Composable
internal fun ReviewStatsSkeleton(modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier.fillMaxWidth().clearAndSetSemantics {},
        color = colors.primary.copy(alpha = 0.025f),
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(width = 1.dp, color = colors.primary.copy(alpha = 0.12f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            repeat(3) { index ->
                if (index > 0) {
                    VerticalDivider(
                        modifier = Modifier.height(36.dp),
                        color = colors.primary.copy(alpha = 0.1f),
                    )
                }
                Column(
                    modifier = Modifier.weight(when (index) { 1 -> 1.2f; 2 -> 1.1f; else -> 1f }),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    SkeletonBlock(modifier = Modifier.fillMaxWidth(0.6f).height(30.dp))
                    SkeletonBlock(modifier = Modifier.fillMaxWidth(0.75f).height(16.dp))
                }
            }
        }
    }
}
