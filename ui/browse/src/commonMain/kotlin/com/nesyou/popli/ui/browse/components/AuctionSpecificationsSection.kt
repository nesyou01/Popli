package com.nesyou.popli.ui.browse.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.brand
import com.nesyou.popli.resources.colorway
import com.nesyou.popli.resources.condition
import com.nesyou.popli.resources.item_details
import com.nesyou.popli.resources.model
import com.nesyou.popli.resources.new_with_box
import com.nesyou.popli.resources.release_year
import com.nesyou.popli.resources.size
import com.nesyou.popli.resources.sku
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun AuctionSpecificationsSection() {
    DetailSection {
        DetailHeading(text = stringResource(Res.string.item_details))
        Column {
            listOf(
                Res.string.brand to "Jordan",
                Res.string.model to "4 Retro",
                Res.string.colorway to "White Thunder",
                Res.string.size to "42 (EU)",
                Res.string.condition to stringResource(Res.string.new_with_box),
                Res.string.release_year to "2024",
                Res.string.sku to "FQ8138-001",
            )
                .forEach { (label, value) ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp)
                    ) {
                        DetailCaption(
                            text = stringResource(label),
                            modifier = Modifier.weight(1f),
                        )

                        Text(
                            text = value,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1.3f),
                            fontWeight = FontWeight.Medium
                        )
                    }
                    HorizontalDivider(
                        color =
                            MaterialTheme.colorScheme.outlineVariant.copy(
                                alpha = .35f
                            )
                    )
                }
        }
    }
}
