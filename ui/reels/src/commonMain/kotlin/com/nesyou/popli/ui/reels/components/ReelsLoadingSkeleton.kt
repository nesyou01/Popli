package com.nesyou.popli.ui.reels.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.progressSemantics
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.dp
import com.nesyou.popli.ui.core.components.SkeletonBlock

@Composable
internal fun ReelsLoadingSkeleton(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.surfaceContainerLow.copy(0.5F)
) {
    Box(
        modifier = modifier.fillMaxSize().progressSemantics()
    ) {
        SkeletonBlock(
            modifier = Modifier.fillMaxSize().alpha(.12f),
            shape = RectangleShape,
            color = color
        )

        Column(
            modifier = Modifier.fillMaxSize().statusBarsPadding().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Spacer(Modifier.height(64.dp))
            Spacer(Modifier.weight(1f))
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    SkeletonBlock(
                        modifier = Modifier.fillMaxWidth(.5f).height(20.dp),
                        color = color
                    )
                    SkeletonBlock(
                        modifier = Modifier.fillMaxWidth().height(14.dp),
                        color = color
                    )
                    SkeletonBlock(
                        modifier = Modifier.fillMaxWidth(.8f).height(14.dp),
                        color = color
                    )
                    SkeletonBlock(
                        modifier = Modifier.fillMaxWidth(.6f).height(12.dp),
                        color = color
                    )
                }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    SkeletonBlock(
                        modifier = Modifier.size(40.dp),
                        shape = CircleShape,
                        color = color
                    )
                    repeat(3) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            SkeletonBlock(
                                modifier = Modifier.size(36.dp),
                                shape = CircleShape,
                                color = color
                            )
                            SkeletonBlock(
                                modifier = Modifier.width(24.dp).height(10.dp),
                                color = color
                            )
                        }
                    }
                }
            }
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface.copy(alpha = .1f),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    SkeletonBlock(
                        modifier = Modifier.height(70.dp).aspectRatio(1.3F),
                        shape = MaterialTheme.shapes.extraSmall,
                        color = color
                    )

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        SkeletonBlock(
                            modifier = Modifier.fillMaxWidth(.85f).height(16.dp),
                            color = color
                        )
                        SkeletonBlock(
                            modifier = Modifier.fillMaxWidth(.5f).height(12.dp),
                            color = color
                        )
                        SkeletonBlock(
                            modifier = Modifier.fillMaxWidth(.4f).height(16.dp),
                            color = color
                        )
                    }
                }
            }
        }
    }
}
