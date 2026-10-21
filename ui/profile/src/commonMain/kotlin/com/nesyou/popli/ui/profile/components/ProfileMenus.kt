package com.nesyou.popli.ui.profile.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.help_support
import com.nesyou.popli.resources.ic_chevron_right
import com.nesyou.popli.resources.ic_document
import com.nesyou.popli.resources.ic_gavel
import com.nesyou.popli.resources.ic_heart
import com.nesyou.popli.resources.ic_help
import com.nesyou.popli.resources.ic_package
import com.nesyou.popli.resources.ic_settings
import com.nesyou.popli.resources.ic_store
import com.nesyou.popli.resources.my_bids
import com.nesyou.popli.resources.my_orders
import com.nesyou.popli.resources.my_shop
import com.nesyou.popli.resources.saved_items
import com.nesyou.popli.resources.settings
import com.nesyou.popli.resources.terms_policies
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ProfileMenus(onAction: (StringResource) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        listOf(
            listOf(
                Res.drawable.ic_package to Res.string.my_orders,
                Res.drawable.ic_gavel to Res.string.my_bids,
                Res.drawable.ic_heart to Res.string.saved_items,
                Res.drawable.ic_store to Res.string.my_shop
            ),
            listOf(
                Res.drawable.ic_settings to Res.string.settings,
                Res.drawable.ic_help to Res.string.help_support,
                Res.drawable.ic_document to Res.string.terms_policies
            ),
        ).forEach { group ->
            OutlinedCard(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                group.forEachIndexed { index, (icon, label) ->
                    Surface(
                        onClick = { onAction(label) },
                        color = MaterialTheme.colorScheme.surface
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 13.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            IconLabel(
                                icon = icon,
                                label = label
                            )

                            Text(
                                text = stringResource(label),
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f),
                                fontWeight = FontWeight.SemiBold
                            )

                            IconLabel(
                                icon = Res.drawable.ic_chevron_right,
                                label = label,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    if (index < group.lastIndex) HorizontalDivider(
                        modifier = Modifier.padding(
                            start = 50.dp,
                            end = 12.dp
                        ), color = MaterialTheme.colorScheme.outlineVariant
                    )
                }
            }
        }
    }
}
