package com.nesyou.popli.ui.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.category
import com.nesyou.popli.resources.condition
import com.nesyou.popli.resources.description
import com.nesyou.popli.resources.ic_package
import com.nesyou.popli.resources.item_details
import com.nesyou.popli.resources.item_information
import com.nesyou.popli.resources.item_title
import com.nesyou.popli.ui.home.sell.SellEvent
import com.nesyou.popli.ui.home.sell.SellState

@Composable
internal fun SellItemDetails(state: SellState) {
    SellHeading(
        icon = Res.drawable.ic_package,
        title = Res.string.item_details,
        subtitle = Res.string.item_information,
    )
    SellMedia(
        photos = state.photos,
        video = state.video,
        onAdd = { state.eventSink(SellEvent.PhotosChanged(state.photos + 1)) },
        onRemove = { state.eventSink(SellEvent.PhotosChanged(state.photos - 1)) },
        onVideo = { state.eventSink(SellEvent.VideoChanged(!state.video)) },
    )
    SellField(
        label = Res.string.item_title,
        value = state.title,
        onValueChange = { state.eventSink(SellEvent.TitleChanged(it)) },
        limit = 80,
    )
    SellField(
        label = Res.string.description,
        value = state.description,
        onValueChange = { state.eventSink(SellEvent.DescriptionChanged(it)) },
        limit = 500,
        multiline = true,
    )

    Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
        SellDropdown(
            label = Res.string.category,
            value = state.category,
            options = listOf("Sneakers", "Clothing", "Accessories", "Electronics"),
            onSelect = { state.eventSink(SellEvent.CategoryChanged(it)) },
            modifier = Modifier.weight(1f),
        )

        SellDropdown(
            label = Res.string.condition,
            value = state.condition,
            options = listOf("New", "Like new", "Good", "Fair"),
            onSelect = { state.eventSink(SellEvent.ConditionChanged(it)) },
            modifier = Modifier.weight(1f),
        )
    }
}
