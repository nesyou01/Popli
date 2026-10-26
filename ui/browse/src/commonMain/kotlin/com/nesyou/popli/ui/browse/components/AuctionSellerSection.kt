package com.nesyou.popli.ui.browse.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nesyou.popli.domain.auction.models.AuctionSeller
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.ic_check_circle_filled
import com.nesyou.popli.resources.seller
import com.nesyou.popli.resources.seller_member_since
import com.nesyou.popli.resources.seller_rating
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun AuctionSellerSection(
    seller: AuctionSeller,
) {
    DetailSection {
        DetailHeading(text = stringResource(Res.string.seller))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            DetailAvatar(
                name = seller.name,
                avatarUrl = seller.avatarUrl,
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
                        text = seller.username ?: seller.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )

                    if (seller.isVerified) Icon(
                        painter = painterResource(Res.drawable.ic_check_circle_filled),
                        contentDescription = null,
                        tint = Color.Unspecified,
                        modifier = Modifier.size(17.dp),
                    )
                }

                DetailCaption(
                    text = stringResource(Res.string.seller_rating, seller.rating?.toString() ?: "—", seller.reviewCount)
                )

                DetailCaption(text = stringResource(Res.string.seller_member_since, seller.createdAt.take(4)))
            }

        }
    }
}
