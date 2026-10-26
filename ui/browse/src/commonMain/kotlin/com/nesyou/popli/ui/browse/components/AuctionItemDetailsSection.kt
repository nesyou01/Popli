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
import androidx.compose.ui.unit.dp
import com.nesyou.popli.domain.auction.models.ItemDetail
import com.nesyou.popli.domain.models.ImmutableList
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.item_details
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun AuctionItemDetailsSection(details: ImmutableList<ItemDetail>) {
    DetailSection {
        DetailHeading(text = stringResource(Res.string.item_details))
        Column {
            details.forEachIndexed { index, detail ->
                if (index > 0) {
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = .35f),
                    )
                }
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                    Text(
                        text = detail.label,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f).padding(end = 12.dp),
                    )
                    Text(
                        text = detail.value,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1.3f),
                    )
                }
            }
        }
    }
}
