package com.nesyou.popli.ui.browse.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.auction_description
import com.nesyou.popli.resources.auction_description_extra
import com.nesyou.popli.resources.description
import com.nesyou.popli.resources.ic_chevron_down
import com.nesyou.popli.resources.read_less
import com.nesyou.popli.resources.read_more
import com.nesyou.popli.ui.core.mutedClickable
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun AuctionDescriptionSection() {
    var expandedDescription by rememberSaveable { mutableStateOf(false) }
    DetailSection {
        DetailHeading(text = stringResource(Res.string.description))
        DetailCaption(text = stringResource(Res.string.auction_description))

        if (expandedDescription)
            DetailCaption(
                text = stringResource(Res.string.auction_description_extra)
            )

        CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.primary) {
            Row(
                modifier = Modifier.mutedClickable {
                    expandedDescription = !expandedDescription
                },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text =
                        stringResource(if (expandedDescription) Res.string.read_less else Res.string.read_more),
                    style = MaterialTheme.typography.labelMedium,
                )

                Spacer(Modifier.width(4.dp))

                Icon(
                    painter = painterResource(Res.drawable.ic_chevron_down),
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
