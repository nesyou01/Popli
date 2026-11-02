package com.nesyou.popli.ui.home.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.create_auction
import com.nesyou.popli.resources.create_auction_hint
import com.nesyou.popli.resources.currency
import com.nesyou.popli.resources.duration
import com.nesyou.popli.resources.fixed_price
import com.nesyou.popli.resources.fixed_price_hint
import com.nesyou.popli.resources.ic_gavel
import com.nesyou.popli.resources.ic_help
import com.nesyou.popli.resources.ic_tag
import com.nesyou.popli.resources.mad
import com.nesyou.popli.ui.core.components.AppRadio
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun SellHeading(
    modifier: Modifier = Modifier,
    icon: DrawableResource,
    title: StringResource,
    subtitle: StringResource,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.padding(bottom = 10.dp),
    ) {
        Surface(
            shape = MaterialTheme.shapes.small,
            color = MaterialTheme.colorScheme.primaryContainer,
        ) {
            Icon(
                painter = painterResource(icon),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(12.dp).size(26.dp),
            )
        }

        Spacer(Modifier.width(12.dp))

        Column {
            Text(
                text = stringResource(title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )

            Text(
                text = stringResource(subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}

@Composable
internal fun SellMethod(auction: Boolean, selected: Boolean, onClick: () -> Unit) {
    SellChoice(
        icon = if (auction) Res.drawable.ic_gavel else Res.drawable.ic_tag,
        title = if (auction) Res.string.create_auction else Res.string.fixed_price,
        subtitle = if (auction) Res.string.create_auction_hint else Res.string.fixed_price_hint,
        selected = selected,
        onClick = onClick,
    )
}

@Composable
internal fun SellChoice(
    icon: DrawableResource,
    title: StringResource,
    subtitle: StringResource,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val borderColor by
        animateColorAsState(
            targetValue =
                if (selected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.outlineVariant,
            animationSpec = tween(180),
            label = "choiceBorder",
        )
    val containerColor by
        animateColorAsState(
            targetValue =
                if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = .25f)
                else MaterialTheme.colorScheme.surface,
            animationSpec = tween(180),
            label = "choiceContainer",
        )
    Surface(
        modifier =
            Modifier.fillMaxWidth().semantics {
                role = Role.RadioButton
                this.selected = selected
            },
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(width = 1.dp, color = borderColor),
        color = containerColor,
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = .45f),
            ) {
                Icon(
                    painter = painterResource(icon),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(12.dp).size(28.dp),
                )
            }

            Column(
                modifier = Modifier.weight(1f).padding(end = 20.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(text = stringResource(title), style = MaterialTheme.typography.titleMedium)

                Text(
                    text = stringResource(subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Medium,
                )
            }

            AppRadio(
                selected = selected,
                onClick = null,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
        }
    }
}

@Composable
internal fun SellNotice(text: StringResource, icon: DrawableResource = Res.drawable.ic_help) {
    Surface(
        shape = MaterialTheme.shapes.small,
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(
                painter = painterResource(icon),
                contentDescription = null,
                modifier = Modifier.size(22.dp),
            )

            Spacer(Modifier.width(10.dp))

            Text(text = stringResource(text), style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
internal fun SellDuration(days: Int) {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = .35f),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                Text(
                    text = stringResource(Res.string.duration),
                    style = MaterialTheme.typography.labelLarge,
                )
                Text(text = "$days days", style = MaterialTheme.typography.bodyMedium)
            }
            VerticalDivider(modifier = Modifier.height(38.dp))
            Column {
                Text(
                    text = stringResource(Res.string.currency),
                    style = MaterialTheme.typography.labelLarge,
                )
                Text(
                    text = stringResource(Res.string.mad),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}
