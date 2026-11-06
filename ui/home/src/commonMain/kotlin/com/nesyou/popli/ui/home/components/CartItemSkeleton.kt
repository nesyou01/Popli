package com.nesyou.popli.ui.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import com.nesyou.popli.ui.common.components.ListingFrame
import com.nesyou.popli.ui.core.components.SkeletonBlock

@Composable
internal fun CartItemSkeleton(modifier: Modifier = Modifier) {
    ListingFrame(
        modifier = modifier.fillMaxWidth().clearAndSetSemantics {},
    ) {
        Row(
            modifier = Modifier.padding(8.dp).height(112.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SkeletonBlock(
                modifier = Modifier.width(104.dp).fillMaxHeight(),
                shape = MaterialTheme.shapes.medium,
            )
            Column(
                modifier = Modifier.weight(1f).fillMaxHeight().padding(vertical = 2.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        SkeletonBlock(Modifier.fillMaxWidth(0.9f).height(18.dp))
                        SkeletonBlock(Modifier.fillMaxWidth(0.65f).height(14.dp))
                    }
                    SkeletonBlock(modifier = Modifier.size(32.dp), shape = CircleShape)
                }
                Spacer(Modifier.weight(1f))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    SkeletonBlock(Modifier.weight(1f).height(18.dp))
                    SkeletonBlock(
                        modifier = Modifier.width(96.dp).height(32.dp),
                        shape = CircleShape,
                    )
                }
            }
        }
    }
}
