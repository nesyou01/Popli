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
import com.nesyou.popli.domain.home.models.LiveShowCard
import com.nesyou.popli.domain.models.ImmutableList
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.ic_eye
import com.nesyou.popli.resources.live_badge
import com.nesyou.popli.resources.live_now
import com.nesyou.popli.resources.recommended_live_shows
import com.nesyou.popli.resources.viewer_count
import com.nesyou.popli.ui.common.components.CurrentBid
import com.nesyou.popli.ui.common.components.Heading
import com.nesyou.popli.ui.common.components.ListingFrame
import com.nesyou.popli.ui.common.components.ListingMedia
import com.nesyou.popli.ui.common.components.formatBid
import com.nesyou.popli.ui.core.components.Badge
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun LiveShowsSection(
    shows: ImmutableList<LiveShowCard>,
    recommended: Boolean = false
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Heading(
            title = stringResource(if (recommended) Res.string.recommended_live_shows else Res.string.live_now),
            isLive = !recommended
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(shows.size) { index ->
                LiveCard(
                    show = shows[index]
                )
            }
        }
    }
}


@Composable
private fun LiveCard(modifier: Modifier = Modifier, show: LiveShowCard) {
    ListingFrame(
        modifier = modifier.width(160.dp)
    ) {
        Box {
            ListingMedia(url = show.thumbnailUrl, modifier = Modifier.fillMaxWidth().height(176.dp))

            Row(
                modifier = Modifier.fillMaxWidth().padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (show.status.equals(
                        "live",
                        ignoreCase = true
                    )
                ) Badge(stringResource(Res.string.live_badge))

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
                                show.viewerCount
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
                    .height(37.dp)
                    .offset(y = (-12).dp)
            ) {
                Surface(
                    modifier = Modifier
                        .requiredSize(30.dp, 50.dp),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHighest,
                    border = BorderStroke(2.dp, MaterialTheme.colorScheme.surface)
                ) {
                    ListingMedia(url = show.seller.avatarUrl, modifier = Modifier.size(50.dp))
                }

                Text(
                    show.seller.username,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            Text(
                show.title,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            CurrentBid(
                price = formatBid(
                    show.activeAuction?.currentBidMinor,
                    show.activeAuction?.currency
                ),
            )
        }
    }
}

