package com.nesyou.popli.ui.browse.overlays

import androidx.compose.runtime.Composable
import com.nesyou.popli.ui.browse.components.AuctionFilterSelection
import com.nesyou.popli.ui.browse.components.AuctionFiltersBottomSheet
import com.slack.circuit.overlay.Overlay
import com.slack.circuit.overlay.OverlayNavigator

//
// Created by Youness Lagmah on 10/24/26.
//

object AuctionFiltersOverlay : Overlay<Unit> {

    @Composable
    override fun Content(navigator: OverlayNavigator<Unit>) {
        AuctionFiltersBottomSheet(
            selection = AuctionFilterSelection(),
            onDismiss = { },
            onApply = { },
        )
    }

}