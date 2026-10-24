package com.nesyou.popli.ui.browse.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import com.nesyou.popli.ui.common.components.ListingFrame
import com.nesyou.popli.ui.core.components.SkeletonBlock

internal fun LazyGridScope.auctionListingsLoadingSkeleton() {
    items(
        count = 6,
        key = { "loadingAuction$it" },
        contentType = { "loadingAuction" },
    ) {
        AuctionListingSkeleton()
    }
}

@Composable
private fun AuctionListingSkeleton() {
    ListingFrame(
        modifier = Modifier.fillMaxWidth().clearAndSetSemantics {},
    ) {
        SkeletonBlock(Modifier.fillMaxWidth().height(120.dp))

        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            SkeletonBlock(Modifier.fillMaxWidth(0.5f).height(16.dp))
            SkeletonBlock(Modifier.fillMaxWidth(0.85f).height(16.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                SkeletonBlock(Modifier.weight(1f).height(16.dp))
                SkeletonBlock(Modifier.weight(1f).height(16.dp))
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                SkeletonBlock(
                    modifier = Modifier.size(22.dp),
                    shape = CircleShape,
                )
                SkeletonBlock(Modifier.fillMaxWidth(0.65f).height(12.dp))
            }
        }
    }
}
