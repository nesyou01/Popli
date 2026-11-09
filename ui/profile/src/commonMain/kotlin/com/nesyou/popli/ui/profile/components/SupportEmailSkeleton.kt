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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import com.nesyou.popli.ui.core.components.SkeletonBlock

@Composable
internal fun SupportEmailSkeleton(modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier.fillMaxWidth().clearAndSetSemantics {},
        color = colors.primary.copy(alpha = 0.025f),
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(width = 1.dp, color = colors.primary.copy(alpha = 0.14f)),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SkeletonBlock(modifier = Modifier.size(36.dp), shape = MaterialTheme.shapes.medium)
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                SkeletonBlock(modifier = Modifier.fillMaxWidth(0.65f).height(16.dp))
                SkeletonBlock(modifier = Modifier.fillMaxWidth(0.9f).height(12.dp))
            }
            SkeletonBlock(modifier = Modifier.size(width = 92.dp, height = 40.dp), shape = MaterialTheme.shapes.extraLarge)
        }
    }
}
