package com.nesyou.popli.ui.explore.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import com.nesyou.popli.ui.common.components.ListingFrame
import com.nesyou.popli.ui.core.components.SkeletonBlock

internal fun LazyListScope.exploreLoadingSkeleton() {
    item(key = "loadingCategories", contentType = "loadingCategories") {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            userScrollEnabled = false,
            modifier = Modifier.clearAndSetSemantics {}
        ) {
            items(7) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    SkeletonBlock(modifier = Modifier.size(54.dp), shape = CircleShape)
                    SkeletonBlock(Modifier.width(48.dp).height(12.dp))
                }
            }
        }
    }
    item(key = "loadingBanner", contentType = "loadingBanner") {
        SkeletonBlock(
            modifier = Modifier.padding(horizontal = 16.dp).fillMaxWidth().aspectRatio(2.18f).clearAndSetSemantics {},
            shape = MaterialTheme.shapes.large,
        )
    }
    item(key = "loadingTrending", contentType = "loadingListings") {
        ListingsSkeleton()
    }
    item(key = "loadingArrivals", contentType = "loadingListings") {
        ListingsSkeleton()
    }
}

@Composable
private fun HeadingSkeleton() {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SkeletonBlock(Modifier.width(152.dp).height(22.dp))
        SkeletonBlock(Modifier.width(48.dp).height(12.dp))
    }
}

@Composable
private fun ListingsSkeleton() {
    Column(
        modifier = Modifier.clearAndSetSemantics {},
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        HeadingSkeleton()
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            userScrollEnabled = false,
        ) {
            items(3) {
                ListingFrame(modifier = Modifier.width(156.dp)) {
                    SkeletonBlock(Modifier.fillMaxWidth().height(120.dp))
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        SkeletonBlock(Modifier.width(90.dp).height(16.dp))
                        SkeletonBlock(Modifier.fillMaxWidth(.85f).height(14.dp))
                        SkeletonBlock(Modifier.fillMaxWidth().height(12.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            SkeletonBlock(modifier = Modifier.size(24.dp), shape = CircleShape)
                            SkeletonBlock(Modifier.width(74.dp).height(10.dp))
                        }
                    }
                }
            }
        }
    }
}
