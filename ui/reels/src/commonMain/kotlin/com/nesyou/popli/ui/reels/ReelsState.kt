package com.nesyou.popli.ui.reels

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import com.nesyou.popli.domain.models.ImmutableList
import com.nesyou.popli.domain.reels.models.Reel
import com.nesyou.popli.domain.reels.models.ReelComment
import com.slack.circuit.runtime.CircuitUiEvent
import com.slack.circuit.runtime.CircuitUiState

@Stable
data class ReelsState(
    val reels: ImmutableList<Reel> = ImmutableList(),
    val isLoading: Boolean = true,
    val feedError: String? = null,
    val hasMore: Boolean = false,
    val pendingLikes: Set<Long> = emptySet(),
    val commentsReelId: Long? = null,
    val comments: ImmutableList<ReelComment> = ImmutableList(),
    val isLoadingComments: Boolean = false,
    val commentsError: String? = null,
    val hasMoreComments: Boolean = false,
    val commentDraft: String = "",
    val isSendingComment: Boolean = false,
    val pendingDeletes: Set<Long> = emptySet(),
    val actionError: String? = null,
    val eventSink: (ReelsEvent) -> Unit,
) : CircuitUiState

@Immutable
sealed interface ReelsEvent : CircuitUiEvent {
    data object LoadMore : ReelsEvent
    data class Viewed(val reelId: Long) : ReelsEvent
    data class ToggleLike(val reelId: Long) : ReelsEvent
    data class OpenComments(val reelId: Long) : ReelsEvent

    data object CloseComments : ReelsEvent

    data object LoadComments : ReelsEvent
    data class ChangeDraft(val value: String) : ReelsEvent

    data object SendComment : ReelsEvent
    data class DeleteComment(val commentId: Long) : ReelsEvent
    data class Share(val reelId: Long) : ReelsEvent
}
