package com.nesyou.popli.ui.common.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nesyou.popli.domain.banners.models.Banner
import com.nesyou.popli.domain.models.ImmutableList
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.banner_page
import com.nesyou.popli.resources.open_banner
import com.nesyou.popli.ui.common.utils.bannerDestination
import com.nesyou.popli.ui.core.components.AsyncImage
import com.nesyou.popli.ui.core.components.PageIndicator
import org.jetbrains.compose.resources.stringResource

@Composable
fun DiscoveryHero(
    banners: ImmutableList<Banner>,
    onBannerClick: (Banner) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (banners.isEmpty()) return

    val pagerState = rememberPagerState(pageCount = { banners.size })
    val colors = MaterialTheme.colorScheme

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .aspectRatio(2.18f)
            .clip(MaterialTheme.shapes.small),
    ) {
        HorizontalPager(
            state = pagerState,
            key = { banners[it].id },
            userScrollEnabled = banners.size > 1,
            modifier = Modifier.fillMaxSize(),
        ) { page ->
            val banner = banners[page]
            val destination = bannerDestination(banner.destinationUrl)
            val openLabel = stringResource(Res.string.open_banner, banner.title)
            val pageDescription = stringResource(Res.string.banner_page, page + 1, banners.size)
            Surface(
                modifier = Modifier.fillMaxSize()
                    .semantics(mergeDescendants = true) { stateDescription = pageDescription }
                    .then(
                        if (destination != null) Modifier.clickable(
                            role = Role.Button,
                            onClickLabel = openLabel,
                            onClick = { onBannerClick(banner) },
                        ) else Modifier
                    ),
                color = colors.surfaceContainerHigh,
            ) {
                Box {
                    AsyncImage(
                        model = banner.imageUrl,
                        modifier = Modifier.fillMaxSize(),
                        contentDescription = null,
                    )
                    Text(
                        text = banner.title,
                        color = colors.inverseOnSurface,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .background(Brush.verticalGradient(listOf(
                                colors.inverseSurface.copy(alpha = 0f),
                                colors.inverseSurface.copy(alpha = 0.9f),
                            )))
                            .padding(start = 16.dp, end = 16.dp, top = 24.dp,
                                bottom = if (banners.size > 1) 36.dp else 16.dp),
                    )
                }
            }
        }

        PageIndicator(
            pageCount = pagerState.pageCount,
            currentPage = pagerState.currentPage,
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 10.dp),
        )
    }
}
