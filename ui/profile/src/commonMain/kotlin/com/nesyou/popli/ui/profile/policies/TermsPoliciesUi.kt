package com.nesyou.popli.ui.profile.policies

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.ic_shield_check
import com.nesyou.popli.resources.policies_empty
import com.nesyou.popli.resources.policies_heading
import com.nesyou.popli.resources.policies_hero_description
import com.nesyou.popli.resources.policies_hero_title
import com.nesyou.popli.resources.terms_policies
import com.nesyou.popli.ui.common.components.EmptyState
import com.nesyou.popli.ui.common.components.ErrorState
import com.nesyou.popli.ui.core.components.BackIconButton
import com.nesyou.popli.ui.core.theme.SCREEN_CONTENT_PADDING
import com.nesyou.popli.ui.navigation.TermsPoliciesScreen
import com.nesyou.popli.ui.profile.components.SupportHero
import com.nesyou.popli.ui.profile.components.SupportTopicRow
import com.nesyou.popli.ui.profile.components.SupportTopicSkeleton
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.screen.Screen
import com.slack.circuit.runtime.ui.Ui
import com.slack.circuit.runtime.ui.ui
import me.tatarka.inject.annotations.Inject
import org.jetbrains.compose.resources.stringResource

@Inject
class TermsPoliciesUiFactory : Ui.Factory {
    override fun create(screen: Screen, context: CircuitContext): Ui<*>? =
        if (screen is TermsPoliciesScreen) ui<TermsPoliciesState> { state, modifier ->
            TermsPoliciesUi(
                state = state,
                modifier = modifier
            )
        } else null
}

@Composable
internal fun TermsPoliciesUi(state: TermsPoliciesState, modifier: Modifier = Modifier) {
    Scaffold(
        modifier = modifier,
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(stringResource(Res.string.terms_policies)) },
                navigationIcon = { BackIconButton(onClick = { state.eventSink(TermsPoliciesEvent.Back) }) },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding).fillMaxSize(),
            contentPadding = SCREEN_CONTENT_PADDING,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "hero") {
                SupportHero(
                    title = stringResource(Res.string.policies_hero_title),
                    description = stringResource(Res.string.policies_hero_description),
                    illustration = Res.drawable.ic_shield_check,
                    illustrationTint = MaterialTheme.colorScheme.primary,
                )
            }
            item(key = "policiesTitle") {
                Text(
                    text = stringResource(Res.string.policies_heading),
                    modifier = Modifier.padding(top = 8.dp, bottom = 2.dp),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
            }
            when {
                state.isLoading -> {
                    items(
                        count = 5,
                        key = { "policySkeleton:$it" },
                        contentType = { "skeleton" }) { SupportTopicSkeleton() }
                }

                state.hasError -> item(key = "error") {
                    ErrorState(
                        onRetry = { state.eventSink(TermsPoliciesEvent.Retry) }
                    )
                }

                else -> {
                    if (state.policies?.isEmpty() == true) {
                        item(key = "empty") { EmptyState(title = stringResource(Res.string.policies_empty)) }
                    } else if (state.policies != null) {
                        items(
                            items = state.policies,
                            key = { it.id },
                            contentType = { "policy" }
                        ) { policy ->
                            SupportTopicRow(
                                title = policy.title,
                                description = policy.description,
                                iconUrl = policy.iconUrl,
                                onClick = { state.eventSink(TermsPoliciesEvent.OpenPolicy(policy.id)) },
                            )
                        }
                    }

                }
            }
        }
    }
}
