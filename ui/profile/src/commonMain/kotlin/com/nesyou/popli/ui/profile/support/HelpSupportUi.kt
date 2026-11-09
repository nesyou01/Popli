package com.nesyou.popli.ui.profile.support

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.chat_with_us
import com.nesyou.popli.resources.close
import com.nesyou.popli.resources.email_us
import com.nesyou.popli.resources.help_support
import com.nesyou.popli.resources.instant_help
import com.nesyou.popli.resources.popular_topics
import com.nesyou.popli.resources.support_email_address
import com.nesyou.popli.ui.core.components.BackIconButton
import com.nesyou.popli.ui.core.theme.SCREEN_CONTENT_PADDING
import com.nesyou.popli.ui.navigation.HelpSupportScreen
import com.nesyou.popli.ui.profile.components.SupportChatPrompt
import com.nesyou.popli.ui.profile.components.SupportContactCard
import com.nesyou.popli.ui.profile.components.SupportHero
import com.nesyou.popli.ui.profile.components.SupportTopicRow
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.screen.Screen
import com.slack.circuit.runtime.ui.Ui
import com.slack.circuit.runtime.ui.ui
import me.tatarka.inject.annotations.Inject
import org.jetbrains.compose.resources.stringResource

@Inject
class HelpSupportUiFactory : Ui.Factory {
    override fun create(screen: Screen, context: CircuitContext): Ui<*>? =
        if (screen is HelpSupportScreen) ui<HelpSupportState> { state, modifier ->
            HelpSupportUi(state = state, modifier = modifier)
        } else null
}

@Composable
internal fun HelpSupportUi(
    state: HelpSupportState,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(stringResource(Res.string.help_support)) },
                navigationIcon = { BackIconButton(onClick = { state.eventSink(HelpSupportEvent.Back) }) },
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
            contentPadding = SCREEN_CONTENT_PADDING,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "hero") { SupportHero() }

            item(key = "contact") {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SupportContactCard(
                        title = stringResource(Res.string.chat_with_us),
                        subtitle = stringResource(Res.string.instant_help),
                        icon = SupportArticle.Chat.icon,
                        onClick = { state.eventSink(HelpSupportEvent.OpenArticle(SupportArticle.Chat)) },
                        modifier = Modifier.weight(1f),
                        containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                    )

                    SupportContactCard(
                        title = stringResource(Res.string.email_us),
                        subtitle = stringResource(Res.string.support_email_address),
                        icon = SupportArticle.Email.icon,
                        onClick = { state.eventSink(HelpSupportEvent.OpenArticle(SupportArticle.Email)) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            item(key = "topicsTitle") {
                Text(
                    text = stringResource(Res.string.popular_topics),
                    modifier = Modifier.padding(top = 8.dp, bottom = 2.dp),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
            }
            SupportArticle.entries.filter { it.description != null }.forEach { article ->
                item(key = article.name, contentType = "supportTopic") {
                    SupportTopicRow(
                        title = stringResource(article.title),
                        description = stringResource(requireNotNull(article.description)),
                        icon = article.icon,
                        onClick = { state.eventSink(HelpSupportEvent.OpenArticle(article)) },
                    )
                }
            }
            item(key = "chatPrompt") {
                SupportChatPrompt(
                    onChat = { state.eventSink(HelpSupportEvent.OpenArticle(SupportArticle.Chat)) },
                    modifier = Modifier.padding(top = 12.dp),
                )
            }
        }
    }
    state.selectedArticle?.let { article ->
        AlertDialog(
            onDismissRequest = { state.eventSink(HelpSupportEvent.DismissArticle) },
            title = { Text(stringResource(article.title)) },
            text = { Text(stringResource(article.body)) },
            confirmButton = {
                TextButton(onClick = { state.eventSink(HelpSupportEvent.DismissArticle) }) {
                    Text(stringResource(Res.string.close))
                }
            },
        )
    }
}
