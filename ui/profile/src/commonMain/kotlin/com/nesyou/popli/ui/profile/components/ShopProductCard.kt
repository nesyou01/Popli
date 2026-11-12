package com.nesyou.popli.ui.profile.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.active
import com.nesyou.popli.resources.draft
import com.nesyou.popli.resources.favorites
import com.nesyou.popli.resources.ic_eye
import com.nesyou.popli.resources.ic_heart
import com.nesyou.popli.resources.ic_more_horizontal
import com.nesyou.popli.resources.more_options
import com.nesyou.popli.resources.price_in_mad
import com.nesyou.popli.resources.sold
import com.nesyou.popli.resources.views
import com.nesyou.popli.ui.common.components.IconLabel
import com.nesyou.popli.ui.core.theme.SuccessGreen
import com.nesyou.popli.ui.core.theme.SuccessGreenContainer
import com.nesyou.popli.ui.profile.shop.ShopProduct
import com.nesyou.popli.ui.profile.shop.ShopProductStatus
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ShopProductCard(
    product: ShopProduct,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ElevatedCard(
        onClick = onClick,
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 1.dp),
    ) {
        Box(modifier = Modifier.padding(3.dp)) {
            Image(
                painter = painterResource(product.image),
                contentDescription = stringResource(product.title),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().aspectRatio(1.5f)
                    .clip(MaterialTheme.shapes.large),
            )
            ShopStatusBadge(
                status = product.status,
                modifier = Modifier.align(Alignment.TopStart).padding(7.dp),
            )

            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 6.dp, end = 8.dp)
                    .size(28.dp)
                    .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.35f), CircleShape)
                    .clip(CircleShape)
                    .clickable(onClick = onClick),
                contentAlignment = Alignment.Center
            ) {
                IconLabel(
                    icon = Res.drawable.ic_more_horizontal,
                    label = Res.string.more_options,
                    tint = MaterialTheme.colorScheme.inverseOnSurface,
                    size = 22.dp,
                )
            }
        }
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = stringResource(product.title),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = stringResource(Res.string.price_in_mad, product.priceMinor / 100),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                ProductMetric(
                    icon = Res.drawable.ic_eye,
                    count = product.views,
                    label = Res.string.views
                )
                ProductMetric(
                    icon = Res.drawable.ic_heart,
                    count = product.favorites,
                    label = Res.string.favorites
                )
            }
        }
    }
}

@Composable
private fun ShopStatusBadge(status: ShopProductStatus, modifier: Modifier = Modifier) {
    val label = when (status) {
        ShopProductStatus.Active -> Res.string.active
        ShopProductStatus.Sold -> Res.string.sold
        ShopProductStatus.Draft -> Res.string.draft
    }
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = if (status == ShopProductStatus.Active) SuccessGreenContainer else colors.surfaceContainerHigh,
        contentColor = if (status == ShopProductStatus.Active) SuccessGreen else colors.onSurfaceVariant,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Spacer(Modifier.size(5.dp).background(LocalContentColor.current, CircleShape))
            Text(text = stringResource(label), style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun ProductMetric(icon: DrawableResource, count: Int, label: StringResource) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        IconLabel(
            icon = icon,
            label = label,
            size = 16.dp,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
