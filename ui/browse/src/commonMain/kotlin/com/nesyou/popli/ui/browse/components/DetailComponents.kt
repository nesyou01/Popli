package com.nesyou.popli.ui.browse.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.auction_title
import com.nesyou.popli.resources.back
import com.nesyou.popli.resources.favorite
import com.nesyou.popli.resources.gallery_photo
import com.nesyou.popli.resources.ic_arrow_back
import com.nesyou.popli.resources.ic_heart
import com.nesyou.popli.resources.ic_more_horizontal
import com.nesyou.popli.resources.ic_share_nodes
import com.nesyou.popli.resources.share
import com.nesyou.popli.ui.core.components.AsyncImage
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun DetailIcon(resource: DrawableResource, description: String? = null) {
    Icon(
        painter = painterResource(resource),
        contentDescription = description,
        modifier = Modifier.size(22.dp),
    )
}

@Composable
internal fun DetailHeading(text: String, action: String? = null, onClick: () -> Unit = {}) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f),
        )
        if (action != null)
            TextButton(
                onClick = onClick,
                contentPadding = PaddingValues(0.dp),
                modifier = Modifier.height(28.dp),
            ) {
                Text(
                    text = action,
                    style = MaterialTheme.typography.labelSmall
                )
            }
    }
}

@Composable
internal fun DetailCaption(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontWeight = FontWeight.Medium
    )
}

@Composable
internal fun DetailAvatar(name: String, large: Boolean = false) {
    Surface(shape = CircleShape, modifier = Modifier.size(if (large) 58.dp else 30.dp)) {
        AsyncImage(
            model =
                when (name) {
                    "layla.ma" -> "https://i.pravatar.cc/120?img=47"
                    "casablanca.sneaks" -> "https://i.pravatar.cc/120?img=13"
                    else -> "https://i.pravatar.cc/120?img=12"
                },
            modifier = Modifier.fillMaxSize(),
            contentDescription = name,
            contentScale = ContentScale.Crop,
        )
    }
}

@Composable
internal fun DetailInfo(
    icon: DrawableResource,
    title: String,
    subtitle: String,
    card: Boolean = false,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.small,
        color =
            if (card) MaterialTheme.colorScheme.surfaceContainerLow
            else MaterialTheme.colorScheme.surface,
        border =
            if (card)
                BorderStroke(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = .45f),
                )
            else null,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            DetailIcon(resource = icon)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(text = title, style = MaterialTheme.typography.titleSmall)
                DetailCaption(text = subtitle)
            }
        }
    }
}

@Composable
internal fun DetailGallery(selected: Int, onSelected: (Int) -> Unit) {
    val photos =
        listOf(
            "https://images.stockx.com/images/Air-Jordan-4-Retro-White-Thunder-Product.jpg?fit=fill&bg=F3F3F3&w=1200&q=85"
        ) +
                listOf("01", "07", "13", "19", "25").map { angle ->
                    "https://images.stockx.com/360/Air-Jordan-4-Retro-White-Thunder/Images/Air-Jordan-4-Retro-White-Thunder/Lv2/img$angle.jpg?w=1200&q=85"
                }

    Box {
        AsyncImage(
            model = photos[selected],
            contentDescription =
                stringResource(Res.string.gallery_photo, selected + 1, photos.size),
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxWidth().aspectRatio(1f),
        )

        Surface(
            modifier = Modifier.align(Alignment.BottomEnd).padding(10.dp),
            shape = MaterialTheme.shapes.small,
            color = MaterialTheme.colorScheme.inverseSurface.copy(alpha = .8f),
        ) {
            Text(
                text = "${selected + 1}/${photos.size}",
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                color = MaterialTheme.colorScheme.inverseOnSurface,
                style = MaterialTheme.typography.labelMedium,
            )
        }
    }

    LazyRow(
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        items(count = photos.size) { index ->
            Surface(
                onClick = { onSelected(index) },
                shape = MaterialTheme.shapes.extraSmall,
                border =
                    if (selected == index)
                        BorderStroke(width = 1.5.dp, color = MaterialTheme.colorScheme.primary)
                    else null,
                modifier = Modifier.size(61.dp),
            ) {
                AsyncImage(
                    model = photos[index],
                    contentDescription =
                        stringResource(Res.string.gallery_photo, index + 1, photos.size),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                        .padding(if (selected == index) 3.dp else 0.dp),
                )
            }
        }
    }
}

@Composable
internal fun DetailQuestion(name: String, question: String, answer: String, time: String) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            DetailAvatar(name = name)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = name, style = MaterialTheme.typography.labelLarge)
                    DetailCaption(text = time)
                }
                Text(text = question, style = MaterialTheme.typography.bodyMedium)
            }
            Icon(
                painter = painterResource(Res.drawable.ic_more_horizontal),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
            )
        }
        Row(
            modifier = Modifier.padding(start = 38.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            DetailAvatar(name = "sneakerz")
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(
                    text = "sneakerz ✓",
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.labelMedium,
                )
                DetailCaption(text = answer)
            }
        }
    }
}

@Composable
internal fun DetailSection(
    spaceBetween: Dp = 8.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(spaceBetween),
        content = content,
    )

    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 20.dp),
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = .35f),
    )
}

@Composable
internal fun TrustBadge(
    icon: DrawableResource,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
) {
    OutlinedCard(
        modifier = modifier,
        colors =
            CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(width = 1.dp, color = MaterialTheme.colorScheme.outlineVariant),
        shape = MaterialTheme.shapes.small
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 3.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            DetailIcon(resource = icon)

            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(vertical = 2.dp)
            )

            Text(
                text = subtitle,
                style =
                    MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Normal,
                    ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
internal fun BidRow(name: String, amount: Int, time: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        DetailAvatar(name = name)
        Text(
            text = name,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodySmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            fontWeight = FontWeight.Medium
        )
        Text(text = "$amount MAD", style = MaterialTheme.typography.labelLarge)
        Text(
            text = time,
            modifier = Modifier.width(108.dp),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.End,
        )
    }
}

@Composable
internal fun DetailBidButton(onClick: () -> Unit, content: @Composable RowScope.() -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(50.dp),
        shape = MaterialTheme.shapes.small,
        content = content,
    )
}

@Composable
internal fun DetailToolbar(
    collapsed: Boolean,
    favorite: Boolean,
    onBack: () -> Unit,
    onShare: () -> Unit,
    onFavorite: () -> Unit,
) {
    Surface(
        color = if (collapsed) MaterialTheme.colorScheme.surface else Color.Transparent
    ) {
        Row(
            modifier =
                Modifier.fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            DetailToolbarButton(
                icon = Res.drawable.ic_arrow_back,
                label = stringResource(Res.string.back),
                overlay = !collapsed,
                onClick = onBack,
            )

            if (collapsed) {
                Text(
                    text = stringResource(Res.string.auction_title),
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            } else
                Spacer(modifier = Modifier.weight(1f))
            DetailToolbarButton(
                icon = Res.drawable.ic_share_nodes,
                label = stringResource(Res.string.share),
                overlay = !collapsed,
                onClick = onShare,
            )

            DetailToolbarButton(
                icon = Res.drawable.ic_heart,
                label = stringResource(Res.string.favorite),
                overlay = !collapsed,
                selected = favorite,
                onClick = onFavorite,
            )
        }
    }
}

@Composable
private fun DetailToolbarButton(
    icon: DrawableResource,
    label: String,
    overlay: Boolean,
    selected: Boolean = false,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color =
            if (overlay) MaterialTheme.colorScheme.surface.copy(alpha = .55f)
            else MaterialTheme.colorScheme.surfaceContainerLow,
        border =
            if (overlay) null
            else BorderStroke(width = 1.dp, color = MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.size(42.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                painter = painterResource(icon),
                contentDescription = label,
                modifier = Modifier.size(22.dp),
                tint =
                    if (selected) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}
