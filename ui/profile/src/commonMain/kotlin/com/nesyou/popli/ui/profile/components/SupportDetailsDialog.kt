package com.nesyou.popli.ui.profile.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.back
import com.nesyou.popli.resources.close
import com.nesyou.popli.resources.error_state_description
import com.nesyou.popli.resources.help_support
import com.nesyou.popli.resources.retry
import com.nesyou.popli.resources.support_no_articles
import com.nesyou.popli.ui.profile.support.HelpSupportEvent
import com.nesyou.popli.ui.profile.support.HelpSupportState
import com.nesyou.popli.ui.profile.support.supportTopicIcon
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun SupportDetailsDialog(state: HelpSupportState) {
    val isArticle = state.selectedArticleSlug != null
    val title = if (isArticle) {
        state.article?.title ?: state.topic?.articles?.firstOrNull { it.slug == state.selectedArticleSlug }?.title
    } else {
        state.topic?.topic?.title ?: state.home?.topics?.firstOrNull { it.slug == state.selectedTopicSlug }?.title
    }
    AlertDialog(
        onDismissRequest = { state.eventSink(HelpSupportEvent.CloseDetails) },
        title = { Text(title ?: stringResource(Res.string.help_support)) },
        text = {
            key(state.selectedTopicSlug, state.selectedArticleSlug) {
                Column(
                    modifier = Modifier.heightIn(max = 440.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (isArticle) {
                        when {
                            state.isLoadingArticle -> SupportArticleSkeleton()
                            state.hasArticleError -> SupportDetailsError(onRetry = { state.eventSink(HelpSupportEvent.RetryArticle) })
                            else -> state.article?.let { article ->
                                SelectionContainer { Text(text = article.body, style = MaterialTheme.typography.bodyMedium) }
                            }
                        }
                    } else {
                        when {
                            state.isLoadingTopic -> repeat(3) { SupportTopicSkeleton() }
                            state.hasTopicError -> SupportDetailsError(onRetry = { state.eventSink(HelpSupportEvent.RetryTopic) })
                            else -> state.topic?.let { topic ->
                                if (topic.articles.isEmpty()) Text(stringResource(Res.string.support_no_articles))
                                topic.articles.forEach { article ->
                                    SupportTopicRow(
                                        title = article.title,
                                        description = article.summary,
                                        icon = supportTopicIcon(topic.topic.icon),
                                        onClick = { state.eventSink(HelpSupportEvent.OpenArticle(article.slug)) },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { state.eventSink(HelpSupportEvent.CloseDetails) }) {
                Text(stringResource(Res.string.close))
            }
        },
        dismissButton = {
            if (isArticle) {
                TextButton(onClick = { state.eventSink(HelpSupportEvent.Back) }) { Text(stringResource(Res.string.back)) }
            }
        },
    )
}

@Composable
private fun SupportDetailsError(onRetry: () -> Unit) {
    Text(text = stringResource(Res.string.error_state_description), color = MaterialTheme.colorScheme.error)
    TextButton(onClick = onRetry) { Text(stringResource(Res.string.retry)) }
}
