package com.nesyou.popli.ui.profile.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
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
internal fun OrderCardSkeleton(modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier.fillMaxWidth().clearAndSetSemantics {},
        shape = MaterialTheme.shapes.small,
        color = colors.surface,
        border = BorderStroke(width = 1.dp, color = colors.primary.copy(alpha = 0.12f)),
        shadowElevation = 0.dp,
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.primaryContainer.copy(alpha = 0.35f))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SkeletonBlock(modifier = Modifier.size(30.dp), shape = MaterialTheme.shapes.extraLarge)
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    SkeletonBlock(modifier = Modifier.fillMaxWidth(0.8f).height(13.dp))
                    SkeletonBlock(modifier = Modifier.fillMaxWidth(0.65f).height(10.dp))
                }
                SkeletonBlock(
                    modifier = Modifier.width(88.dp).height(28.dp),
                    shape = MaterialTheme.shapes.extraLarge,
                )
            }
            HorizontalDivider(color = colors.primary.copy(alpha = 0.04f))
            Row(
                modifier = Modifier.padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SkeletonBlock(modifier = Modifier.size(84.dp), shape = MaterialTheme.shapes.small)
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    SkeletonBlock(modifier = Modifier.fillMaxWidth(0.95f).height(14.dp))
                    SkeletonBlock(modifier = Modifier.fillMaxWidth(0.65f).height(10.dp))
                    SkeletonBlock(modifier = Modifier.fillMaxWidth(0.75f).height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        SkeletonBlock(modifier = Modifier.weight(1f).height(11.dp))
                        VerticalDivider(
                            modifier = Modifier.height(24.dp),
                            color = colors.primary.copy(alpha = 0.12f),
                        )
                        Column(
                            modifier = Modifier.weight(2f),
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            SkeletonBlock(modifier = Modifier.fillMaxWidth(0.65f).height(10.dp))
                            SkeletonBlock(modifier = Modifier.fillMaxWidth().height(18.dp))
                        }
                    }
                }
            }
            Surface(
                modifier = Modifier.padding(start = 10.dp, end = 10.dp, bottom = 10.dp).fillMaxWidth(),
                shape = MaterialTheme.shapes.small,
                color = colors.primaryContainer,
            ) {
                Row(
                    modifier = Modifier.padding(start = 14.dp, top = 7.dp, bottom = 7.dp, end = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    SkeletonBlock(modifier = Modifier.size(21.dp), shape = MaterialTheme.shapes.extraSmall)
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        SkeletonBlock(modifier = Modifier.fillMaxWidth(0.9f).height(10.dp))
                        SkeletonBlock(modifier = Modifier.fillMaxWidth(0.7f).height(12.dp))
                    }
                    SkeletonBlock(
                        modifier = Modifier.width(100.dp).height(34.dp),
                        shape = MaterialTheme.shapes.extraLarge,
                    )
                }
            }
        }
    }
}
