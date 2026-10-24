package com.nesyou.popli.ui.core.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.SliderColors
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.rememberRangeSliderState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

//
// Created by Youness Lagmah on 10/24/26.
//

@Composable
fun AppRangeSlider(
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: SliderColors = SliderDefaults.colors(
        thumbColor = MaterialTheme.colorScheme.primary,
        activeTrackColor = MaterialTheme.colorScheme.primary,
        inactiveTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
    )
) {
    val state = rememberRangeSliderState()

    RangeSlider(
        modifier = modifier,
        state = state,
        colors = colors,
        startThumb = {
            DragThumb()
        },
        endThumb = {
            DragThumb()
        },
        enabled = enabled,
        track = {
            SliderDefaults.Track(
                colors = colors,
                enabled = enabled,
                rangeSliderState = state,
                thumbTrackGapSize = 0.dp,
            )
        }
    )
}


@Composable
private fun DragThumb(modifier: Modifier = Modifier) {
    Spacer(
        modifier = modifier
            .size(25.dp)
            .background(MaterialTheme.colorScheme.primary, CircleShape)
            .border(2.5.dp, MaterialTheme.colorScheme.surface, CircleShape)
    )
}
