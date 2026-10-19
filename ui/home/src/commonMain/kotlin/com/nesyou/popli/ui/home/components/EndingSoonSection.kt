package com.nesyou.popli.ui.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.automatic_watch
import com.nesyou.popli.resources.designer_wallet
import com.nesyou.popli.resources.ending_soon
import com.nesyou.popli.resources.mirrorless_camera
import com.nesyou.popli.resources.retro_sneakers
import com.nesyou.popli.resources.seller_camera
import com.nesyou.popli.resources.seller_luxe
import com.nesyou.popli.resources.seller_sneakerz
import com.nesyou.popli.resources.seller_vintage

@Composable
internal fun EndingSoonSection() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Heading(Res.string.ending_soon, clock = true)
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(4) { index ->
                AuctionCard(
                    listOf(
                        Res.string.automatic_watch,
                        Res.string.retro_sneakers,
                        Res.string.mirrorless_camera,
                        Res.string.designer_wallet
                    )[index],
                    listOf(
                        Res.string.seller_vintage,
                        Res.string.seller_sneakerz,
                        Res.string.seller_camera,
                        Res.string.seller_luxe
                    )[index],
                    listOf("620", "540", "1,800", "420")[index],
                    listOf(12, 8, 24, 9)[index],
                    listOf("02:14", "04:27", "07:36", "09:12")[index],
                    Modifier.width(132.dp),
                    compact = true,
                )
            }
        }
    }
}
