package com.nesyou.popli.ui.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.auctions_for_you
import com.nesyou.popli.resources.blue_sneakers
import com.nesyou.popli.resources.collectible_card
import com.nesyou.popli.resources.digital_watch
import com.nesyou.popli.resources.seller_collectibles
import com.nesyou.popli.resources.seller_sneaker
import com.nesyou.popli.resources.seller_techdeals
import com.nesyou.popli.resources.seller_yassine
import com.nesyou.popli.resources.wireless_earbuds

@Composable
internal fun AuctionGrid() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Heading(Res.string.auctions_for_you)
        repeat(2) { row ->
            Row(
                Modifier.padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                repeat(2) { column ->
                    val index = row * 2 + column
                    AuctionCard(
                        listOf(
                            Res.string.digital_watch,
                            Res.string.blue_sneakers,
                            Res.string.collectible_card,
                            Res.string.wireless_earbuds
                        )[index],
                        listOf(
                            Res.string.seller_yassine,
                            Res.string.seller_sneaker,
                            Res.string.seller_collectibles,
                            Res.string.seller_techdeals
                        )[index],
                        listOf("320", "780", "1,150", "620")[index],
                        listOf(14, 22, 36, 18)[index],
                        listOf("04:32", "12:45", "28:17", "16:03")[index],
                        Modifier.weight(1f),
                    )
                }
            }
        }
    }
}
