package com.nesyou.popli.ui.home.sell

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
    val attributes: Map<String, TextFieldState> = emptyMap()
)
