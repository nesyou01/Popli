package com.nesyou.popli.utils

import androidx.compose.runtime.Composable
import com.slack.circuit.runtime.Navigator
import com.slack.circuit.runtime.navigation.NavStack

@Composable
expect fun rememberCircuitNavigator(navStack: NavStack<out NavStack.Record>): Navigator