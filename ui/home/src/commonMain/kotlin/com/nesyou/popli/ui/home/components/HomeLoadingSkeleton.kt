package com.nesyou.popli.ui.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import com.nesyou.popli.ui.common.components.ListingFrame
import com.nesyou.popli.ui.core.shimmer

internal fun LazyListScope.homeLoadingSkeleton() {
    item(key = "loadingCategories", contentType = "loadingCategories") { CategorySkeleton() }
    item(key = "loadingLiveNow", contentType = "loadingLiveShows") { LiveShowsSkeleton() }
    item(key = "loadingAuctions", contentType = "loadingAuctions") { AuctionGridSkeleton() }
    item(key = "loadingEndingSoon", contentType = "loadingEndingSoon") { EndingSoonSkeleton() }
    item(key = "loadingRecommendedLiveShows", contentType = "loadingLiveShows") { LiveShowsSkeleton() }
}

@Composable
private fun CategorySkeleton() {
    LazyRow(
        modifier = Modifier.clearAndSetSemantics {},
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        userScrollEnabled = false,
    ) {
        items(8) {
            Column(
                modifier = Modifier.width(52.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                SkeletonBlock(Modifier.size(42.dp))
                SkeletonBlock(Modifier.width(40.dp).height(10.dp))
                Spacer(Modifier.height(8.dp))
            }
        }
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
private fun LiveShowsSkeleton() {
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
                ListingFrame(modifier = Modifier.width(160.dp)) {
                    SkeletonBlock(Modifier.fillMaxWidth().height(176.dp))
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        SellerSkeleton()
                        SkeletonBlock(Modifier.fillMaxWidth().height(14.dp))
                        SkeletonBlock(Modifier.width(64.dp).height(10.dp))
                        SkeletonBlock(Modifier.width(80.dp).height(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun AuctionGridSkeleton() {
    Column(
        modifier = Modifier.clearAndSetSemantics {},
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        HeadingSkeleton()
        repeat(2) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                repeat(2) { AuctionSkeleton(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun EndingSoonSkeleton() {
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
            items(4) { AuctionSkeleton(modifier = Modifier.width(132.dp), compact = true) }
        }
    }
}

@Composable
private fun AuctionSkeleton(modifier: Modifier = Modifier, compact: Boolean = false) {
    ListingFrame(modifier = modifier) {
        SkeletonBlock(Modifier.fillMaxWidth().height(if (compact) 100.dp else 116.dp))
        Column(
            modifier = Modifier.padding(if (compact) 8.dp else 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SkeletonBlock(Modifier.fillMaxWidth(0.6f).height(14.dp))
            SkeletonBlock(Modifier.fillMaxWidth(0.85f).height(12.dp))
            SkeletonBlock(Modifier.fillMaxWidth(0.7f).height(10.dp))
            SellerSkeleton()
        }
    }
}

@Composable
private fun SellerSkeleton() {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        SkeletonBlock(modifier = Modifier.size(22.dp), shape = CircleShape)
        SkeletonBlock(Modifier.fillMaxWidth(0.65f).height(10.dp))
    }
}

@Composable
private fun SkeletonBlock(
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.extraSmall,
) {
    Box(modifier = modifier.clip(shape).shimmer())
}
