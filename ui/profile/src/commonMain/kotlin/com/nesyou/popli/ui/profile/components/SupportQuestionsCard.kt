package com.nesyou.popli.ui.profile.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.error_state_description
import com.nesyou.popli.resources.ic_chevron_down
import com.nesyou.popli.resources.ic_chevron_up
import com.nesyou.popli.resources.question_collapsed
import com.nesyou.popli.resources.question_expanded
import com.nesyou.popli.resources.retry
import com.nesyou.popli.ui.core.mutedClickable
import com.nesyou.popli.ui.profile.support.topic.SupportTopicEvent
import com.nesyou.popli.ui.profile.support.topic.SupportTopicState
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun SupportQuestionsCard(state: SupportTopicState, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = colors.surface,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(width = 1.dp, color = colors.primary.copy(alpha = 0.14f)),
    ) {
        Column {
            state.topic?.articles?.forEachIndexed { index, question ->
                if (index > 0) HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    color = colors.primary.copy(alpha = 0.1f),
                )
                val expanded = question.slug == state.expandedSlug
                val description = stringResource(if (expanded) Res.string.question_expanded else Res.string.question_collapsed)

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { stateDescription = description }
                        .mutedClickable {
                            state.eventSink(SupportTopicEvent.ToggleArticle(question.slug))
                        },
                    color = colors.surface,
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = question.title,
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )

                        Icon(
                            painter = painterResource(if (expanded) Res.drawable.ic_chevron_up else Res.drawable.ic_chevron_down),
                            contentDescription = null,
                            tint = colors.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }

                AnimatedVisibility(expanded) {
                    Column(
                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        when {
                            state.isLoadingArticle -> SupportArticleSkeleton()
                            state.hasArticleError -> {
                                Text(
                                    text = stringResource(Res.string.error_state_description),
                                    color = colors.error
                                )
                                TextButton(onClick = { state.eventSink(SupportTopicEvent.RetryArticle) }) {
                                    Text(stringResource(Res.string.retry))
                                }
                            }

                            else -> state.article?.let { article ->
                                SelectionContainer {
                                    Text(
                                        text = article.body,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colors.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
