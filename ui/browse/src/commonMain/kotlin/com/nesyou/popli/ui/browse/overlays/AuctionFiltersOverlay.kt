package com.nesyou.popli.ui.browse.overlays

import androidx.compose.runtime.Composable
import com.nesyou.popli.ui.browse.components.AuctionFilterSelection
import com.nesyou.popli.ui.browse.components.AuctionFiltersBottomSheet
import com.slack.circuit.overlay.Overlay
import com.slack.circuit.overlay.OverlayNavigator

//
// Created by Youness Lagmah on 10/24/26.
//


sealed interface AuctionFiltersOverlayEvent {
    data object Dismiss : AuctionFiltersOverlayEvent
    data class Apply(
        val selection: AuctionFilterSelection
    ) : AuctionFiltersOverlayEvent
}

data class AuctionFiltersOverlay(
    private val selection: AuctionFilterSelection
) : Overlay<AuctionFiltersOverlayEvent> {


    @Composable
    override fun Content(navigator: OverlayNavigator<AuctionFiltersOverlayEvent>) {
        AuctionFiltersBottomSheet(
            selection = selection,
            onDismiss = { navigator.finish(AuctionFiltersOverlayEvent.Dismiss) },
            onApply = { navigator.finish(AuctionFiltersOverlayEvent.Apply(it)) },
        )
    }

}