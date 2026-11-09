package com.nesyou.popli.ui.profile.support

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import com.nesyou.popli.domain.support.models.SupportArticle
import com.nesyou.popli.domain.support.models.SupportHome
import com.nesyou.popli.domain.support.models.SupportTopicDetails
import com.slack.circuit.runtime.CircuitUiEvent
import com.slack.circuit.runtime.CircuitUiState

@Stable
data class HelpSupportState(
    val home: SupportHome? = null,
    val isLoading: Boolean = true,
    val hasError: Boolean = false,
    val selectedTopicSlug: String? = null,
    val topic: SupportTopicDetails? = null,
    val isLoadingTopic: Boolean = false,
    val hasTopicError: Boolean = false,
    val selectedArticleSlug: String? = null,
    val article: SupportArticle? = null,
    val isLoadingArticle: Boolean = false,
    val hasArticleError: Boolean = false,
    val eventSink: (HelpSupportEvent) -> Unit,
) : CircuitUiState {
    val email: String? get() = home?.email?.takeIf { it.isNotBlank() }
}

@Immutable
sealed interface HelpSupportEvent : CircuitUiEvent {
    data object Back : HelpSupportEvent
    data object Retry : HelpSupportEvent
    data class OpenTopic(val slug: String) : HelpSupportEvent
    data object RetryTopic : HelpSupportEvent
    data class OpenArticle(val slug: String) : HelpSupportEvent
    data object RetryArticle : HelpSupportEvent
    data object CloseDetails : HelpSupportEvent
}
