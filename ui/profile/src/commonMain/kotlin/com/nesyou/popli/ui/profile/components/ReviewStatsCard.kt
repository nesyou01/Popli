package com.nesyou.popli.ui.profile.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.average_rating
import com.nesyou.popli.resources.ic_chart_column
import com.nesyou.popli.resources.ic_laurel
import com.nesyou.popli.resources.ic_star_filled
import com.nesyou.popli.resources.no_ratings
import com.nesyou.popli.resources.positive_reviews
import com.nesyou.popli.resources.reviews
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ReviewStatsCard(
    count: Long,
    averageRating: Double?,
    positivePercentage: Double,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = colors.primary.copy(alpha = 0.025f),
        border = BorderStroke(width = 1.dp, color = colors.primary.copy(alpha = 0.12f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ReviewMetric(label = stringResource(Res.string.reviews), modifier = Modifier.weight(1f)) {
                Icon(
                    painter = painterResource(Res.drawable.ic_star_filled),
                    contentDescription = null,
                    tint = colors.secondary,
                    modifier = Modifier.size(22.dp),
                )
                ReviewMetricValue(count.toString())
            }
            VerticalDivider(modifier = Modifier.height(36.dp), color = colors.primary.copy(alpha = 0.1f))
            ReviewMetric(label = stringResource(Res.string.average_rating), modifier = Modifier.weight(1.2f)) {
                Icon(
                    painter = painterResource(Res.drawable.ic_laurel),
                    contentDescription = null,
                    tint = colors.primary.copy(alpha = 0.4f),
                    modifier = Modifier.size(width = 14.dp, height = 30.dp),
                )
                ReviewMetricValue(averageRating?.toString() ?: stringResource(Res.string.no_ratings))
                Icon(
                    painter = painterResource(Res.drawable.ic_laurel),
                    contentDescription = null,
                    tint = colors.primary.copy(alpha = 0.4f),
                    modifier = Modifier.size(width = 14.dp, height = 30.dp).graphicsLayer(scaleX = -1f),
                )
            }
            VerticalDivider(modifier = Modifier.height(36.dp), color = colors.primary.copy(alpha = 0.1f))
            ReviewMetric(label = stringResource(Res.string.positive_reviews), modifier = Modifier.weight(1.1f)) {
                Icon(
                    painter = painterResource(Res.drawable.ic_chart_column),
                    contentDescription = null,
                    tint = colors.primary,
                    modifier = Modifier.size(22.dp),
                )
                ReviewMetricValue("$positivePercentage%")
            }
        }
    }
}

@Composable
private fun ReviewMetric(
    label: String,
    modifier: Modifier = Modifier,
    value: @Composable () -> Unit,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            value()
        }
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun ReviewMetricValue(value: String) {
    Text(text = value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
}
