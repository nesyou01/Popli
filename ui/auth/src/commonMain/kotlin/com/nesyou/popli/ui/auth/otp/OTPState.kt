package com.nesyou.popli.ui.auth.otp

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import com.nesyou.popli.domain.models.ImmutableList
import com.slack.circuit.runtime.CircuitUiEvent
import com.slack.circuit.runtime.CircuitUiState

//
// Created by Youness Lagmah on 9/9/26.
//

@Stable
data class OTPState(
    val email: String = "unes@gmail.com",
    val otpDigits: ImmutableList<String> = ImmutableList(List(6) { "" }),
    val timerSeconds: Int = 45,
    val isLoading: Boolean = false,
    val eventSink: (OTPEvent) -> Unit
) : CircuitUiState {
    val isOTPComplete: Boolean get() = otpDigits.all { it.isNotEmpty() }
}

@Immutable
sealed interface OTPEvent : CircuitUiEvent {

    data object BackClicked : OTPEvent
    data class OTPDigitChanged(val index: Int, val value: String) : OTPEvent
    data object ContinueClicked : OTPEvent
    data object ResendClicked : OTPEvent
}
