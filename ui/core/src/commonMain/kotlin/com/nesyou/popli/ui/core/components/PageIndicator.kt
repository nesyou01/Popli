package com.nesyou.popli.ui.core.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp

@Composable
fun PageIndicator(
    pageCount: Int,
    currentPage: Int,
    modifier: Modifier = Modifier,
    activeColor: Color = MaterialTheme.colorScheme.inverseOnSurface,
    inactiveColor: Color = activeColor.copy(alpha = 0.45f),
    containerColor: Color = MaterialTheme.colorScheme.scrim.copy(alpha = 0.35f),
) {
    if (pageCount <= 1) return

    Row(
        modifier = modifier
            .background(color = containerColor, shape = CircleShape)
            .padding(horizontal = 8.dp, vertical = 6.dp)
            .clearAndSetSemantics {},
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(pageCount) { index ->
            val selected = currentPage == index
            Box(
                modifier = Modifier
                    .animateContentSize()
                    .size(width = if (selected) 12.dp else 6.dp, height = 6.dp)
                    .background(
                        color = if (selected) activeColor else inactiveColor,
                        shape = CircleShape,
                    ),
            )
        }
    }
}
