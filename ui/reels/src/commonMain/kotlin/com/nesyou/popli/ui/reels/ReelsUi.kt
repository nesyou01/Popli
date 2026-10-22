package com.nesyou.popli.ui.reels

import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.nesyou.popli.ui.navigation.ReelsScreen
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.screen.Screen
import com.slack.circuit.runtime.ui.Ui
import com.slack.circuit.runtime.ui.ui
import me.tatarka.inject.annotations.Inject

@Inject
class ReelsUiFactory : Ui.Factory {
    override fun create(screen: Screen, context: CircuitContext): Ui<*>? = when (screen) {
        is ReelsScreen -> ui<ReelsState> { state, modifier ->
            ReelsUi(
                state = state,
                modifier = modifier
            )
        }

        else -> null
    }
}

@Composable
fun ReelsUi(
    state: ReelsState,
    modifier: Modifier = Modifier
) {

    Surface(
        modifier = modifier,
    ) {

    }

}
