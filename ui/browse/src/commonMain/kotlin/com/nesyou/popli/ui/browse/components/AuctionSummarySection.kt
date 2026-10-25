package com.nesyou.popli.ui.browse.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.auction_subtitle
import com.nesyou.popli.resources.auction_title
import com.nesyou.popli.resources.authentic
import com.nesyou.popli.resources.bid_count
import com.nesyou.popli.resources.buyer_protection
import com.nesyou.popli.resources.condition
import com.nesyou.popli.resources.current_bid
import com.nesyou.popli.resources.ic_clock
import com.nesyou.popli.resources.ic_gavel
import com.nesyou.popli.resources.ic_help
import com.nesyou.popli.resources.ic_package
import com.nesyou.popli.resources.ic_shield_check
import com.nesyou.popli.resources.ic_truck
import com.nesyou.popli.resources.invalid_max_bid
import com.nesyou.popli.resources.max_bid_label
import com.nesyou.popli.resources.max_bid_status
import com.nesyou.popli.resources.new_with_box
import com.nesyou.popli.resources.place_bid
import com.nesyou.popli.resources.secure_payment
import com.nesyou.popli.resources.set_max_bid
import com.nesyou.popli.resources.ships_from
import com.nesyou.popli.resources.time_left
import com.nesyou.popli.resources.today_end
import com.nesyou.popli.resources.verified_by_popli
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun AuctionSummarySection(
    currentBid: Int,
    bidCount: Int,
    maxBid: Int?,
    time: String,
    onPlaceBid: () -> Unit,
    onSetMaxBid: (Int) -> Unit,
) {
    var maxInput by rememberSaveable { mutableStateOf("600") }
    var maxError by rememberSaveable { mutableStateOf(false) }

    DetailSection {
        Column {
            Text(
                text = stringResource(Res.string.auction_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )

            Spacer(Modifier.height(4.dp))

            DetailCaption(text = stringResource(Res.string.auction_subtitle))
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                DetailCaption(text = stringResource(Res.string.current_bid))

                Text(
                    text = "${currentBid} MAD",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                )

                DetailCaption(
                    text = stringResource(Res.string.bid_count, bidCount)
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                VerticalDivider(
                    modifier = Modifier.height(58.dp),
                    color = MaterialTheme.colorScheme.outlineVariant,
                )

                Column(horizontalAlignment = Alignment.Start) {
                    DetailCaption(text = stringResource(Res.string.time_left))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            painter =
                                painterResource(
                                    Res.drawable.ic_clock
                                ),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = time,
                            color = MaterialTheme.colorScheme.error,
                            style =
                                MaterialTheme.typography.titleLarge.copy(
                                    fontSize = 19.sp
                                ),
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    DetailCaption(text = stringResource(Res.string.today_end))
                }
            }
        }

        DetailBidButton(onClick = onPlaceBid) {
            Text(text = stringResource(Res.string.place_bid))
        }

        Surface(
            shape = MaterialTheme.shapes.small,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border =
                BorderStroke(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant,
                ),
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(Res.string.max_bid_label),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Icon(
                        painter =
                            painterResource(
                                Res.drawable.ic_help
                            ),
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedTextField(
                        value = maxInput,
                        onValueChange = {
                            maxInput = it.filter(Char::isDigit).take(7)
                            maxError = false
                        },
                        modifier = Modifier.weight(1f).height(48.dp),
                        textStyle = MaterialTheme.typography.titleMedium,
                        colors =
                            OutlinedTextFieldDefaults.colors(
                                unfocusedContainerColor =
                                    MaterialTheme.colorScheme.surface,
                                unfocusedBorderColor =
                                    MaterialTheme.colorScheme.outlineVariant,
                            ),
                        singleLine = true,
                        isError = maxError,
                        keyboardOptions =
                            KeyboardOptions(keyboardType = KeyboardType.Number),
                        suffix = { Text(text = "MAD") },
                        shape = MaterialTheme.shapes.small,
                    )

                    FilledTonalButton(
                        onClick = {
                            val amount = maxInput.toIntOrNull()
                            maxError = amount == null || amount <= currentBid
                            if (!maxError && amount != null) {
                                onSetMaxBid(amount)
                            }
                        },
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.height(44.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp),
                        colors =
                            ButtonDefaults.filledTonalButtonColors(
                                containerColor =
                                    MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.primary,
                            ),
                    ) {
                        DetailIcon(resource = Res.drawable.ic_gavel)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(Res.string.set_max_bid),
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                }
                if (maxError)
                    Text(
                        text = stringResource(Res.string.invalid_max_bid),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                    )
                maxBid?.let {
                    DetailCaption(
                        text =
                            stringResource(Res.string.max_bid_status, it.toString())
                    )
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            TrustBadge(
                icon = Res.drawable.ic_shield_check,
                title = stringResource(Res.string.authentic),
                subtitle = stringResource(Res.string.verified_by_popli),
                modifier = Modifier.weight(1f),
            )
            TrustBadge(
                icon = Res.drawable.ic_truck,
                title = stringResource(Res.string.ships_from),
                subtitle = "Casablanca",
                modifier = Modifier.weight(1f),
            )
            TrustBadge(
                icon = Res.drawable.ic_shield_check,
                title = stringResource(Res.string.buyer_protection),
                subtitle = stringResource(Res.string.secure_payment),
                modifier = Modifier.weight(1f),
            )
            TrustBadge(
                icon = Res.drawable.ic_package,
                title = stringResource(Res.string.condition),
                subtitle = stringResource(Res.string.new_with_box),
                modifier = Modifier.weight(1f),
            )
        }
    }
}
