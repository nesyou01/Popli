package com.nesyou.popli.ui.profile.support.topic

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import com.nesyou.popli.domain.support.models.SupportArticle
import com.nesyou.popli.domain.support.models.SupportTopicDetails
import com.slack.circuit.runtime.CircuitUiEvent
import com.slack.circuit.runtime.CircuitUiState

@Stable
data class SupportTopicState(
    val title: String,
    val description: String,
    val email: String? = null,
    val topic: SupportTopicDetails? = null,
    val isLoading: Boolean = true,
    val hasError: Boolean = false,
    val expandedSlug: String? = null,
    val article: SupportArticle? = null,
    val isLoadingArticle: Boolean = false,
    val hasArticleError: Boolean = false,
    val eventSink: (SupportTopicEvent) -> Unit,
) : CircuitUiState

@Immutable
sealed interface SupportTopicEvent : CircuitUiEvent {
    data object Back : SupportTopicEvent
    data object Retry : SupportTopicEvent
    data class ToggleArticle(val slug: String) : SupportTopicEvent
    data object RetryArticle : SupportTopicEvent
}
