package com.nesyou.popli.ui.browse.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import com.nesyou.popli.ui.core.components.SkeletonBlock

@Composable
internal fun AuctionDetailsLoadingSkeleton(modifier: Modifier = Modifier) {
    LazyColumn(
        modifier = modifier.fillMaxSize().clearAndSetSemantics {},
        contentPadding = PaddingValues(bottom = 24.dp),
    ) {
        item(
            key = "loadingGallery",
            contentType = "loadingGallery",
        ) {
            GallerySkeleton()
        }
        item(
            key = "loadingSummary",
            contentType = "loadingSummary",
        ) {
            SummarySkeleton()
        }
        item(
            key = "loadingSeller",
            contentType = "loadingSeller",
        ) {
            DetailSection {
                SkeletonBlock(Modifier.fillMaxWidth(0.25f).height(20.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    SkeletonBlock(modifier = Modifier.size(58.dp), shape = CircleShape)
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        SkeletonBlock(Modifier.fillMaxWidth(0.5f).height(18.dp))
                        SkeletonBlock(Modifier.fillMaxWidth(0.7f).height(14.dp))
                        SkeletonBlock(Modifier.fillMaxWidth(0.6f).height(14.dp))
                    }
                }
            }
        }
        item(
            key = "loadingDescription",
            contentType = "loadingDescription",
        ) {
            DetailSection {
                SkeletonBlock(Modifier.fillMaxWidth(0.35f).height(20.dp))
                repeat(3) {
                    SkeletonBlock(Modifier.fillMaxWidth().height(14.dp))
                }
                SkeletonBlock(Modifier.fillMaxWidth(0.65f).height(14.dp))
            }
        }
        item(
            key = "loadingBids",
            contentType = "loadingBids",
        ) {
            DetailSection(spaceBetween = 10.dp) {
                SkeletonBlock(Modifier.fillMaxWidth(0.45f).height(20.dp))
                repeat(5) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        SkeletonBlock(modifier = Modifier.size(30.dp), shape = CircleShape)
                        SkeletonBlock(Modifier.weight(1f).height(14.dp))
                        SkeletonBlock(Modifier.weight(0.7f).height(14.dp))
                        SkeletonBlock(Modifier.weight(1f).height(12.dp))
                    }
                }
            }
        }
        item(
            key = "loadingQuestions",
            contentType = "loadingQuestions",
        ) {
            DetailSection {
                SkeletonBlock(Modifier.fillMaxWidth(0.35f).height(20.dp))
                repeat(2) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        SkeletonBlock(modifier = Modifier.size(30.dp), shape = CircleShape)
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            SkeletonBlock(Modifier.fillMaxWidth(0.45f).height(14.dp))
                            SkeletonBlock(Modifier.fillMaxWidth().height(14.dp))
                            SkeletonBlock(Modifier.fillMaxWidth(0.35f).height(12.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GallerySkeleton() {
    SkeletonBlock(
        modifier = Modifier.fillMaxWidth().aspectRatio(1f),
        shape = MaterialTheme.shapes.extraSmall,
    )
    LazyRow(
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        items(count = 6) {
            SkeletonBlock(
                modifier = Modifier.size(61.dp),
                shape = MaterialTheme.shapes.extraSmall,
            )
        }
    }
}

@Composable
private fun SummarySkeleton() {
    DetailSection {
        SkeletonBlock(Modifier.fillMaxWidth(0.85f).height(24.dp))
        SkeletonBlock(Modifier.fillMaxWidth(0.4f).height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(32.dp),
        ) {
            repeat(2) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SkeletonBlock(Modifier.fillMaxWidth(0.6f).height(14.dp))
                    SkeletonBlock(Modifier.fillMaxWidth().height(28.dp))
                    SkeletonBlock(Modifier.fillMaxWidth(0.45f).height(14.dp))
                }
            }
        }
        SkeletonBlock(Modifier.fillMaxWidth().height(50.dp))
        SkeletonBlock(Modifier.fillMaxWidth(0.6f).height(14.dp))
    }
}
