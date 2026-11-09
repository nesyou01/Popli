package com.nesyou.popli.ui.profile.support.topic

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.help_support
import com.nesyou.popli.resources.popular_questions
import com.nesyou.popli.resources.support_no_articles
import com.nesyou.popli.ui.common.components.EmptyState
import com.nesyou.popli.ui.common.components.ErrorState
import com.nesyou.popli.ui.core.components.BackIconButton
import com.nesyou.popli.ui.core.theme.SCREEN_CONTENT_PADDING
import com.nesyou.popli.ui.navigation.SupportTopicScreen
import com.nesyou.popli.ui.profile.components.SupportEmailContact
import com.nesyou.popli.ui.profile.components.SupportQuestionsCard
import com.nesyou.popli.ui.profile.components.SupportQuestionsSkeleton
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.screen.Screen
import com.slack.circuit.runtime.ui.Ui
import com.slack.circuit.runtime.ui.ui
import me.tatarka.inject.annotations.Inject
import org.jetbrains.compose.resources.stringResource

@Inject
class SupportTopicUiFactory : Ui.Factory {
    override fun create(screen: Screen, context: CircuitContext): Ui<*>? =
        if (screen is SupportTopicScreen) ui<SupportTopicState> { state, modifier ->
            SupportTopicUi(state = state, modifier = modifier)
        } else null
}

@Composable
internal fun SupportTopicUi(state: SupportTopicState, modifier: Modifier = Modifier) {
    Scaffold(
        modifier = modifier,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(state.title.ifBlank { stringResource(Res.string.help_support) })

                        if (state.description.isNotBlank()) Text(
                            text = state.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                navigationIcon = { BackIconButton(onClick = { state.eventSink(SupportTopicEvent.Back) }) },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding).fillMaxSize(),
            contentPadding = SCREEN_CONTENT_PADDING,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item(key = "questionsTitle") {
                Text(
                    text = stringResource(Res.string.popular_questions),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            when {
                state.isLoading -> item(key = "questionsSkeleton") {
                    SupportQuestionsSkeleton()
                }

                state.hasError -> item(key = "error") {
                    ErrorState(onRetry = {
                        state.eventSink(
                            SupportTopicEvent.Retry
                        )
                    })
                }

                state.topic?.articles?.isEmpty() == true -> item(key = "empty") {
                    EmptyState(
                        title = stringResource(
                            Res.string.support_no_articles
                        )
                    )
                }

                state.topic != null -> item(key = "questions") { SupportQuestionsCard(state = state) }
            }
            state.email?.let { email ->
                item(key = "email") {
                    SupportEmailContact(
                        email = email,
                        modifier = Modifier.padding(top = 12.dp)
                    )
                }
            }
        }
    }
}
