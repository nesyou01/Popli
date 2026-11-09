package com.nesyou.popli.ui.profile.support

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.close
import com.nesyou.popli.resources.email_us
import com.nesyou.popli.resources.help_support
import com.nesyou.popli.resources.popular_topics
import com.nesyou.popli.resources.support_email_unavailable
import com.nesyou.popli.resources.support_no_topics
import com.nesyou.popli.ui.common.components.EmptyState
import com.nesyou.popli.ui.common.components.ErrorState
import com.nesyou.popli.ui.core.components.BackIconButton
import com.nesyou.popli.ui.core.theme.SCREEN_CONTENT_PADDING
import com.nesyou.popli.ui.navigation.HelpSupportScreen
import com.nesyou.popli.ui.profile.components.SupportDetailsDialog
import com.nesyou.popli.ui.profile.components.SupportEmailPrompt
import com.nesyou.popli.ui.profile.components.SupportEmailSkeleton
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
class HelpSupportUiFactory : Ui.Factory {
    override fun create(screen: Screen, context: CircuitContext): Ui<*>? =
        if (screen is HelpSupportScreen) ui<HelpSupportState> { state, modifier -> HelpSupportUi(state = state, modifier = modifier) } else null
}

@Composable
internal fun HelpSupportUi(state: HelpSupportState, modifier: Modifier = Modifier) {
    val uriHandler = LocalUriHandler.current
    var emailOpenFailed by remember { mutableStateOf(false) }
    Scaffold(
        modifier = modifier,
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(stringResource(Res.string.help_support)) },
                navigationIcon = { BackIconButton(onClick = { state.eventSink(HelpSupportEvent.Back) }) },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding).fillMaxSize(),
            contentPadding = SCREEN_CONTENT_PADDING,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "hero") { SupportHero() }
            item(key = "topicsTitle") {
                Text(
                    text = stringResource(Res.string.popular_topics),
                    modifier = Modifier.padding(top = 8.dp, bottom = 2.dp),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
            }
            when {
                state.isLoading -> {
                    items(count = 5, key = { "topicSkeleton:$it" }, contentType = { "skeleton" }) { SupportTopicSkeleton() }
                    item(key = "emailSkeleton") { SupportEmailSkeleton() }
                }
                state.hasError -> item(key = "error") { ErrorState(onRetry = { state.eventSink(HelpSupportEvent.Retry) }) }
                else -> {
                    val home = state.home
                    if (home != null && home.topics.isEmpty()) {
                        item(key = "empty") { EmptyState(title = stringResource(Res.string.support_no_topics)) }
                    }
                    items(items = home?.topics.orEmpty(), key = { it.id }, contentType = { "supportTopic" }) { topic ->
                        SupportTopicRow(
                            title = topic.title,
                            description = topic.description,
                            icon = supportTopicIcon(topic.icon),
                            onClick = { state.eventSink(HelpSupportEvent.OpenTopic(topic.slug)) },
                        )
                    }
                    state.email?.let { email ->
                        item(key = "emailPrompt") {
                            SupportEmailPrompt(
                                email = email,
                                onEmail = {
                                    try { uriHandler.openUri("mailto:$email") }
                                    catch (_: Exception) { emailOpenFailed = true }
                                },
                                modifier = Modifier.padding(top = 12.dp),
                            )
                        }
                    }
                }
            }
        }
    }
    if (state.selectedTopicSlug != null) SupportDetailsDialog(state = state)
    if (emailOpenFailed) {
        AlertDialog(
            onDismissRequest = { emailOpenFailed = false },
            title = { Text(stringResource(Res.string.email_us)) },
            text = { Text(stringResource(Res.string.support_email_unavailable, state.email.orEmpty())) },
            confirmButton = { TextButton(onClick = { emailOpenFailed = false }) { Text(stringResource(Res.string.close)) } },
        )
    }
}
