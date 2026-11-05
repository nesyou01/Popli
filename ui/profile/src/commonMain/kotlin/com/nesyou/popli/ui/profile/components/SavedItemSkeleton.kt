package com.nesyou.popli.ui.profile.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import com.nesyou.popli.ui.common.components.ListingFrame
import com.nesyou.popli.ui.core.components.SkeletonBlock

@Composable
internal fun SavedItemSkeleton(modifier: Modifier = Modifier) {
    ListingFrame(
        modifier = modifier.fillMaxWidth().clearAndSetSemantics {},
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().height(170.dp).padding(6.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SkeletonBlock(
                modifier = Modifier.width(120.dp).fillMaxHeight(),
                shape = MaterialTheme.shapes.small,
            )
            Column(
                modifier = Modifier.weight(1f).fillMaxHeight().padding(vertical = 5.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SkeletonBlock(Modifier.fillMaxWidth(0.85f).height(14.dp))
                SkeletonBlock(Modifier.fillMaxWidth(0.6f).height(10.dp))
                SkeletonBlock(Modifier.fillMaxWidth(0.7f).height(10.dp))
                SkeletonBlock(Modifier.width(72.dp).height(20.dp))
                Spacer(Modifier.weight(1f))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    SkeletonBlock(Modifier.fillMaxWidth(0.35f).height(20.dp))
                    SkeletonBlock(Modifier.fillMaxWidth(0.8f).height(30.dp))
                }
            }
        }
    }
}
