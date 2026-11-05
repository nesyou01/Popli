package com.nesyou.popli.ui.home.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import com.nesyou.popli.ui.core.components.SkeletonBlock

internal fun LazyListScope.sellCategoriesLoadingSkeleton(
    count: Int = 6,
    keyPrefix: String = "categoryLoading",
) {
    items(
        count = count,
        key = { "$keyPrefix-$it" },
        contentType = { "categorySkeleton" },
    ) { index ->
        CategorySkeletonRow(labelWidth = if (index % 2 == 0) 136 else 104)
    }
}

@Composable
internal fun CategorySkeletonRow(labelWidth: Int) {
    Surface(
        modifier = Modifier.fillMaxWidth().clearAndSetSemantics {},
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(width = 1.dp, color = MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier
                .heightIn(min = 64.dp)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SkeletonBlock(modifier = Modifier.size(40.dp), shape = MaterialTheme.shapes.small)
            SkeletonBlock(modifier = Modifier.width(labelWidth.dp).height(20.dp))
            Spacer(modifier = Modifier.weight(1f))
            SkeletonBlock(modifier = Modifier.size(24.dp), shape = CircleShape)
        }
    }
}
