package com.nesyou.popli.ui.home.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.designer_bags_more
import com.nesyou.popli.resources.ic_eye
import com.nesyou.popli.resources.iphone_more
import com.nesyou.popli.resources.live_badge
import com.nesyou.popli.resources.live_now
import com.nesyou.popli.resources.recommended_live_shows
import com.nesyou.popli.resources.seller_kickz
import com.nesyou.popli.resources.seller_luxe
import com.nesyou.popli.resources.seller_techvault
import com.nesyou.popli.resources.viewer_count
import com.nesyou.popli.resources.vintage_sneaker_auction
import com.nesyou.popli.ui.core.components.Badge
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun LiveShowsSection(recommended: Boolean = false) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Heading(
            title = if (recommended) Res.string.recommended_live_shows else Res.string.live_now,
            live = !recommended
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(3) { index ->
                LiveCard(
                    index = index
                )
            }
        }
    }
}


@Composable
private fun LiveCard(modifier: Modifier = Modifier, index: Int) {
    ListingFrame(
        modifier = modifier.width(160.dp)
    ) {
        Box {
            EmptyMedia(modifier = Modifier.fillMaxWidth().height(176.dp))

            Row(
                modifier = Modifier.fillMaxWidth().padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Badge(stringResource(Res.string.live_badge))

                Surface(
                    color = MaterialTheme.colorScheme.inverseSurface,
                    shape = MaterialTheme.shapes.extraSmall
                ) {
                    Row(
                        modifier = Modifier.padding(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            painter = painterResource(Res.drawable.ic_eye),
                            null,
                            Modifier.size(12.dp)
                        )
                        Text(
                            stringResource(
                                Res.string.viewer_count,
                                listOf(248, 162, 98)[index]
                            ),
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier.padding(start = 10.dp, end = 10.dp, bottom = 14.dp),
        ) {
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .height(35.dp)
                    .offset(y = (-14).dp)
            ) {
                Surface(
                    modifier = Modifier
                        .requiredSize(30.dp, 50.dp),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHighest,
                    border = BorderStroke(2.dp, MaterialTheme.colorScheme.surface)
                ) {}

                Text(
                    stringResource(
                        listOf(
                            Res.string.seller_kickz,
                            Res.string.seller_luxe,
                            Res.string.seller_techvault
                        )[index]
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            Text(
                stringResource(
                    listOf(
                        Res.string.vintage_sneaker_auction,
                        Res.string.designer_bags_more,
                        Res.string.iphone_more
                    )[index]
                ),
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            CurrentBid(
                price = listOf("450", "1,200", "3,500")[index],
            )
        }
    }
}

