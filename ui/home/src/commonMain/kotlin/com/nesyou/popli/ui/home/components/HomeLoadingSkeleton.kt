package com.nesyou.popli.ui.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import com.nesyou.popli.ui.common.components.ListingFrame
import com.nesyou.popli.ui.core.components.SkeletonBlock

internal fun LazyListScope.homeCategoriesLoadingSkeleton() {
    item(key = "loadingCategories", contentType = "loadingCategories") {
        CategorySkeleton()
    }
}

internal fun LazyListScope.homeLoadingSkeleton() {
    item(key = "loadingAuctions", contentType = "loadingAuctions") {
        AuctionSectionSkeleton(endingSoon = false)
    }
    item(key = "loadingEndingSoon", contentType = "loadingEndingSoon") {
        AuctionSectionSkeleton(endingSoon = true)
    }
}

@Composable
internal fun CategorySkeleton() {
    LazyRow(
        modifier = Modifier.clearAndSetSemantics {},
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        userScrollEnabled = false,
    ) {
        items(8) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                SkeletonBlock(modifier = Modifier.size(54.dp), shape = CircleShape)
                Box(modifier = Modifier.padding(start = 6.dp, end = 6.dp, bottom = 8.dp)) {
                    SkeletonBlock(Modifier.width(42.dp).height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun HeadingSkeleton(endingSoon: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (endingSoon) SkeletonBlock(Modifier.size(22.dp))
            SkeletonBlock(Modifier.width(152.dp).height(24.dp))
        }
        SkeletonBlock(Modifier.width(62.dp).height(16.dp))
    }
}

@Composable
internal fun AuctionSectionSkeleton(endingSoon: Boolean) {
    Column(
        modifier = Modifier.clearAndSetSemantics {},
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        HeadingSkeleton(endingSoon = endingSoon)
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            userScrollEnabled = false,
        ) {
            items(4) {
                AuctionSkeleton(
                    modifier = Modifier.width(150.dp),
                    endingSoon = endingSoon,
                )
            }
        }
    }
}

@Composable
internal fun AuctionSkeleton(modifier: Modifier, endingSoon: Boolean) {
    ListingFrame(modifier = modifier) {
        Box {
            SkeletonBlock(Modifier.fillMaxWidth().height(116.dp))
            SkeletonBlock(
                modifier = Modifier.align(Alignment.TopEnd).padding(6.dp).size(32.dp),
                shape = CircleShape,
            )
        }
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            if (endingSoon) {
                SkeletonBlock(
                    modifier = Modifier.width(76.dp).height(24.dp),
                    shape = CircleShape,
                )
            }
            SkeletonBlock(Modifier.fillMaxWidth(0.9f).height(20.dp))
            SkeletonBlock(Modifier.width(68.dp).height(16.dp))
            SkeletonBlock(Modifier.width(88.dp).height(20.dp))
            if (endingSoon) SkeletonBlock(Modifier.width(48.dp).height(16.dp))
        }
    }
}
