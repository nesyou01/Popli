package com.nesyou.popli.ui.browse.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.ic_check_circle_filled
import com.nesyou.popli.resources.ic_chevron_right
import com.nesyou.popli.resources.member_since
import com.nesyou.popli.resources.seller
import com.nesyou.popli.resources.seller_reputation
import com.nesyou.popli.resources.view_profile
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun AuctionSellerSection(
    onViewProfile: () -> Unit,
) {
    DetailSection {
        DetailHeading(text = stringResource(Res.string.seller))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            DetailAvatar(
                name = "sneakerz",
                large = true
            )

            Column(
                modifier = Modifier.weight(1f),
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "sneakerz",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )

                    Icon(
                        painter = painterResource(Res.drawable.ic_check_circle_filled),
                        contentDescription = null,
                        tint = Color.Unspecified,
                        modifier = Modifier.size(17.dp),
                    )
                }

                DetailCaption(
                    text = stringResource(Res.string.seller_reputation)
                )

                DetailCaption(text = stringResource(Res.string.member_since))
            }

            FilledTonalButton(
                onClick = onViewProfile,
                shape = MaterialTheme.shapes.extraSmall,
                colors =
                    ButtonDefaults.filledTonalButtonColors(
                        containerColor =
                            MaterialTheme.colorScheme.surfaceContainerLow,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                    ),
                contentPadding = PaddingValues(horizontal = 12.dp),
            ) {
                Text(
                    text = stringResource(Res.string.view_profile),
                    style = MaterialTheme.typography.labelMedium,
                )

                Spacer(Modifier.width(5.dp))

                Icon(
                    painter = painterResource(Res.drawable.ic_chevron_right),
                    contentDescription = null,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}
