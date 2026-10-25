package com.nesyou.popli.ui.browse.components

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.authenticity
import com.nesyou.popli.resources.authenticity_detail
import com.nesyou.popli.resources.buyer_protection
import com.nesyou.popli.resources.buyer_protection_detail
import com.nesyou.popli.resources.delivery_days
import com.nesyou.popli.resources.estimated_delivery
import com.nesyou.popli.resources.ic_map_pin
import com.nesyou.popli.resources.ic_shield_check
import com.nesyou.popli.resources.ic_truck
import com.nesyou.popli.resources.shipping_city
import com.nesyou.popli.resources.shipping_delivery
import com.nesyou.popli.resources.ships_from
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun AuctionShippingSection() {
    DetailSection {
        DetailHeading(text = stringResource(Res.string.shipping_delivery))

        Column {
            DetailInfo(
                icon = Res.drawable.ic_map_pin,
                title = stringResource(Res.string.ships_from),
                subtitle = stringResource(Res.string.shipping_city),
            )

            HorizontalDivider()

            DetailInfo(
                icon = Res.drawable.ic_truck,
                title = stringResource(Res.string.estimated_delivery),
                subtitle = stringResource(Res.string.delivery_days),
            )
        }

        DetailInfo(
            icon = Res.drawable.ic_shield_check,
            title = stringResource(Res.string.authenticity),
            subtitle = stringResource(Res.string.authenticity_detail),
            card = true,
        )

        DetailInfo(
            icon = Res.drawable.ic_shield_check,
            title = stringResource(Res.string.buyer_protection),
            subtitle = stringResource(Res.string.buyer_protection_detail),
            card = true,
        )
    }
}
