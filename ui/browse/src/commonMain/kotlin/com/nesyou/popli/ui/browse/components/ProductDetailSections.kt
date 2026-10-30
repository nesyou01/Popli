package com.nesyou.popli.ui.browse.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.authenticity
import com.nesyou.popli.resources.authenticity_description
import com.nesyou.popli.resources.buyer_protection
import com.nesyou.popli.resources.delivery_estimate
import com.nesyou.popli.resources.estimated_delivery
import com.nesyou.popli.resources.four_days_ago
import com.nesyou.popli.resources.ic_map_pin
import com.nesyou.popli.resources.ic_shield_check
import com.nesyou.popli.resources.ic_truck
import com.nesyou.popli.resources.one_week_ago
import com.nesyou.popli.resources.protection_description
import com.nesyou.popli.resources.questions_total
import com.nesyou.popli.resources.review_authentic
import com.nesyou.popli.resources.review_quality
import com.nesyou.popli.resources.review_shipping
import com.nesyou.popli.resources.reviews_total
import com.nesyou.popli.resources.sample_answer
import com.nesyou.popli.resources.sample_question
import com.nesyou.popli.resources.shipping_delivery
import com.nesyou.popli.resources.shipping_location
import com.nesyou.popli.resources.ships_from
import com.nesyou.popli.resources.three_days_ago
import com.nesyou.popli.resources.two_days_ago
import com.nesyou.popli.resources.view_all
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ProductTrustBadge(
    icon: DrawableResource,
    title: StringResource,
    caption: StringResource,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        border = BorderStroke(width = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 3.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            DetailIcon(resource = icon)
            Text(
                text = stringResource(title),
                style = MaterialTheme.typography.labelSmall,
                textAlign = TextAlign.Center,
                minLines = 2
            )
            Text(
                text = stringResource(caption),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                minLines = 2
            )
        }
    }
}

@Composable
internal fun ProductShippingSection() {
    DetailSection(spaceBetween = 16.dp) {
        DetailHeading(text = stringResource(Res.string.shipping_delivery))
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DetailIcon(resource = Res.drawable.ic_map_pin)
                Column {
                    Text(
                        text = stringResource(Res.string.ships_from),
                        style = MaterialTheme.typography.labelMedium
                    )
                    DetailCaption(text = stringResource(Res.string.shipping_location))
                }
            }
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DetailIcon(resource = Res.drawable.ic_truck)
                Column {
                    Text(
                        text = stringResource(Res.string.estimated_delivery),
                        style = MaterialTheme.typography.labelMedium
                    )
                    DetailCaption(text = stringResource(Res.string.delivery_estimate))
                }
            }
        }
        ProductAssurance(
            title = Res.string.authenticity,
            description = Res.string.authenticity_description
        )
        ProductAssurance(
            title = Res.string.buyer_protection,
            description = Res.string.protection_description
        )
    }
}

@Composable
private fun ProductAssurance(title: StringResource, description: StringResource) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = MaterialTheme.shapes.small
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DetailIcon(resource = Res.drawable.ic_shield_check)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(text = stringResource(title), style = MaterialTheme.typography.titleSmall)
                DetailCaption(text = stringResource(description))
            }
        }
    }
}

@Composable
internal fun ProductReviewsSection(showAll: Boolean, onViewAll: () -> Unit) {
    val names = listOf("yassine.ma", "layla.sneaks", "amine.0")
    val reviews =
        listOf(Res.string.review_quality, Res.string.review_shipping, Res.string.review_authentic)
    val times = listOf(Res.string.two_days_ago, Res.string.four_days_ago, Res.string.one_week_ago)
    DetailSection(spaceBetween = 14.dp) {
        DetailHeading(
            text = stringResource(Res.string.reviews_total, 312),
            action = if (showAll) null else stringResource(Res.string.view_all),
            onClick = onViewAll
        )
        names.take(if (showAll) 3 else 2).forEachIndexed { index, name ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                DetailAvatar(name = name, avatarUrl = "https://i.pravatar.cc/80?img=${index + 11}")
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = name,
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "★★★★★",
                            color = MaterialTheme.colorScheme.tertiary,
                            style = MaterialTheme.typography.labelMedium
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(times[index]),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    DetailCaption(text = stringResource(reviews[index]))
                }
            }
            if (index < (if (showAll) 2 else 1)) HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant.copy(
                    alpha = .35f
                )
            )
        }
    }
}

@Composable
internal fun ProductQuestionsSection() {
    DetailSection(spaceBetween = 12.dp) {
        DetailHeading(text = stringResource(Res.string.questions_total, 1))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            DetailAvatar(name = "karim.b", avatarUrl = "https://i.pravatar.cc/80?img=12")
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(text = "karim.b", style = MaterialTheme.typography.labelMedium)
                Text(
                    text = stringResource(Res.string.sample_question),
                    style = MaterialTheme.typography.bodyMedium
                )
                DetailCaption(text = stringResource(Res.string.three_days_ago))
                Row(
                    modifier = Modifier.padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DetailAvatar(name = "sneakerz", avatarUrl = "https://i.pravatar.cc/80?img=13")
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(
                            text = "sneakerz ✓",
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        DetailCaption(text = stringResource(Res.string.sample_answer))
                    }
                }
            }
        }
    }
}

