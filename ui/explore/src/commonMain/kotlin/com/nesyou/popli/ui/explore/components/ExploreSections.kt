package com.nesyou.popli.ui.explore.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.discover_description
import com.nesyou.popli.resources.ic_bottle
import com.nesyou.popli.resources.ic_card
import com.nesyou.popli.resources.ic_clock
import com.nesyou.popli.resources.ic_home
import com.nesyou.popli.resources.ic_phone
import com.nesyou.popli.resources.ic_shirt
import com.nesyou.popli.resources.ic_shoe
import com.nesyou.popli.resources.item_count
import com.nesyou.popli.resources.no_results
import com.nesyou.popli.resources.shop_by_category
import com.nesyou.popli.resources.top_sellers
import com.nesyou.popli.ui.common.components.AuctionCard
import com.nesyou.popli.ui.common.components.Heading
import com.nesyou.popli.ui.core.components.AsyncImage
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun Banner(onBrowse: () -> Unit) {
    Card(
        onClick = onBrowse,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
        shape = MaterialTheme.shapes.small,
    ) {
        AsyncImage(
            model = "https://www.shutterstock.com/image-vector/modern-black-friday-banner-template-260nw-2679734079.jpg",
            contentDescription = stringResource(Res.string.discover_description),
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(2.45f),
        )
    }
}

@Composable
internal fun ListingSection(
    title: org.jetbrains.compose.resources.StringResource,
    listings: List<ExploreListing>
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Heading(title = title)

        if (listings.isEmpty()) {
            Text(
                stringResource(Res.string.no_results),
                modifier = Modifier.padding(horizontal = 16.dp),
                style = MaterialTheme.typography.bodyMedium
            )
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(items = listings, key = { it.auction.id }) { listing ->
                AuctionCard(
                    auction = listing.auction,
                    modifier = Modifier.width(156.dp),
                    explore = true
                )
            }
        }
    }
}

@Composable
internal fun CategoryGrid(onCategorySelected: (Long?) -> Unit) {
    val categories = exploreCategories.drop(1)
    val icons = listOf(
        Res.drawable.ic_shoe,
        Res.drawable.ic_shirt,
        Res.drawable.ic_card,
        Res.drawable.ic_phone,
        Res.drawable.ic_bottle,
        Res.drawable.ic_clock,
        Res.drawable.ic_clock,
        Res.drawable.ic_home
    )

    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Heading(title = Res.string.shop_by_category)

        FlowRow(
            modifier = Modifier.padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            categories.forEachIndexed { index, category ->
                Surface(
                    onClick = { onCategorySelected(category.id) },
                    shape = MaterialTheme.shapes.small,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 12.dp, horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            painter = painterResource(icons[index]),
                            contentDescription = null,
                            modifier = Modifier.size(22.dp)
                        )

                        Text(
                            category.name,
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun TopSellers() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Heading(title = Res.string.top_sellers)
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(items = exploreSellers, key = { it.id }) { seller ->
                Column(
                    modifier = Modifier.width(64.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
                        modifier = Modifier.size(60.dp)
                    ) {
                        AsyncImage(model = seller.avatarUrl, modifier = Modifier.padding(3.dp))
                    }
                    Text(
                        seller.username,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        stringResource(Res.string.item_count, 124 - seller.id.toInt() * 13),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
