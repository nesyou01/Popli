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
import com.nesyou.popli.domain.home.models.Auction
import com.nesyou.popli.domain.home.models.Category
import com.nesyou.popli.domain.home.models.Seller
import com.nesyou.popli.domain.models.ImmutableList
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.discover_description
import com.nesyou.popli.resources.ic_bottle
import com.nesyou.popli.resources.ic_card
import com.nesyou.popli.resources.ic_clock
import com.nesyou.popli.resources.ic_grid
import com.nesyou.popli.resources.ic_home
import com.nesyou.popli.resources.ic_phone
import com.nesyou.popli.resources.ic_radio
import com.nesyou.popli.resources.ic_shirt
import com.nesyou.popli.resources.ic_shoe
import com.nesyou.popli.resources.item_count
import com.nesyou.popli.resources.shop_by_category
import com.nesyou.popli.resources.top_sellers
import com.nesyou.popli.ui.common.components.AuctionCard
import com.nesyou.popli.ui.common.components.Heading
import com.nesyou.popli.ui.core.components.AsyncImage
import org.jetbrains.compose.resources.StringResource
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
    title: StringResource,
    listings: ImmutableList<Auction>
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Heading(title = title)

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(items = listings, key = { it.id }) { listing ->
                AuctionCard(
                    auction = listing,
                    modifier = Modifier.width(156.dp),
                    explore = true
                )
            }
        }
    }
}

@Composable
internal fun CategoryGrid(
    categories: ImmutableList<Category>,
    selectedCategoryId: Long?,
    onCategorySelected: (Long?) -> Unit,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Heading(title = Res.string.shop_by_category)

        FlowRow(
            modifier = Modifier.padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            categories.forEach { category ->
                val selected = selectedCategoryId == category.id

                Surface(
                    onClick = { onCategorySelected(if (selected) null else category.id) },
                    color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                    shape = MaterialTheme.shapes.small,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 12.dp, horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            painter = painterResource(
                                when (category.icon.removePrefix("ic_").lowercase()) {
                                    "radio", "live" -> Res.drawable.ic_radio
                                    "shoe", "sneakers" -> Res.drawable.ic_shoe
                                    "shirt", "fashion" -> Res.drawable.ic_shirt
                                    "card", "collectibles" -> Res.drawable.ic_card
                                    "phone", "electronics" -> Res.drawable.ic_phone
                                    "bottle", "beauty" -> Res.drawable.ic_bottle
                                    "clock", "vintage", "watches" -> Res.drawable.ic_clock
                                    "home", "home & living" -> Res.drawable.ic_home
                                    else -> Res.drawable.ic_grid
                                }
                            ),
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
internal fun TopSellers(sellers: ImmutableList<Seller>) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Heading(title = Res.string.top_sellers)

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(items = sellers, key = { it.id }) { seller ->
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
                    seller.itemCount?.let { count ->
                        Text(
                            text = stringResource(Res.string.item_count, count),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
