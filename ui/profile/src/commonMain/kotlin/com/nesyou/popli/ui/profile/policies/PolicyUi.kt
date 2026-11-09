package com.nesyou.popli.ui.profile.policies

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.terms_policies
import com.nesyou.popli.ui.common.components.ErrorState
import com.nesyou.popli.ui.core.components.BackIconButton
import com.nesyou.popli.ui.core.theme.SCREEN_CONTENT_PADDING
import com.nesyou.popli.ui.navigation.PolicyScreen
import com.nesyou.popli.ui.profile.components.PolicyHtml
import com.nesyou.popli.ui.profile.components.SupportArticleSkeleton
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.screen.Screen
import com.slack.circuit.runtime.ui.Ui
import com.slack.circuit.runtime.ui.ui
import me.tatarka.inject.annotations.Inject
import org.jetbrains.compose.resources.stringResource

@Inject
class PolicyUiFactory : Ui.Factory {
    override fun create(screen: Screen, context: CircuitContext): Ui<*>? =
        if (screen is PolicyScreen) ui<PolicyState> { state, modifier ->
            PolicyUi(state = state, modifier = modifier)
        } else null
}

@Composable
internal fun PolicyUi(state: PolicyState, modifier: Modifier = Modifier) {
    Scaffold(
        modifier = modifier,
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(state.title.ifBlank { stringResource(Res.string.terms_policies) }) },
                navigationIcon = { BackIconButton(onClick = { state.eventSink(PolicyEvent.Back) }) },
            )
        },
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            when {
                state.isLoading -> {
                    SupportArticleSkeleton(
                        modifier = Modifier.padding(
                            SCREEN_CONTENT_PADDING
                        )
                    )
                }

                state.hasError ->
                    ErrorState(onRetry = { state.eventSink(PolicyEvent.Retry) })

                else -> state.details?.let { details ->
                    if (details.bodyFormat == "html") {
                        PolicyHtml(
                            body = details.body,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        SelectionContainer(
                            modifier = Modifier.verticalScroll(rememberScrollState())
                        ) {
                            Text(
                                text = details.body,
                                modifier = Modifier.padding(SCREEN_CONTENT_PADDING)
                            )
                        }
                    }
                }
            }
        }
    }
}
