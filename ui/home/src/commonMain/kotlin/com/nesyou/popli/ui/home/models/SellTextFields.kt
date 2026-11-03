package com.nesyou.popli.ui.home.models

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Stable

@Stable
data class SellTextFields(
    val title: TextFieldState = TextFieldState(),
    val description: TextFieldState = TextFieldState(),
    val price: TextFieldState = TextFieldState(),
    val increment: TextFieldState = TextFieldState(),
    val weight: TextFieldState = TextFieldState(),
    val dimensions: TextFieldState = TextFieldState(),
    val attributes: Map<String, TextFieldState> = emptyMap(),
) {
    internal fun inputs(): Map<SellInput, TextFieldState> = mapOf(
        SellInput.Title to title,
        SellInput.Description to description,
        SellInput.Price to price,
        SellInput.Increment to increment,
        SellInput.Weight to weight,
        SellInput.Dimensions to dimensions,
    ) + attributes.mapKeys { SellInput.Attribute(it.key) }
}
