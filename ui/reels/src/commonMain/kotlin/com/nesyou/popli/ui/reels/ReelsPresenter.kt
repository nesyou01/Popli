package com.nesyou.popli.ui.reels

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.nesyou.popli.domain.models.ImmutableList
import com.nesyou.popli.domain.reels.models.Reel
import com.nesyou.popli.domain.reels.models.ReelComment
import com.nesyou.popli.domain.reels.repositories.ReelsRepository
import com.nesyou.popli.ui.common.utils.localizedMessage
import com.nesyou.popli.ui.navigation.ReelsScreen
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.Navigator
import com.slack.circuit.runtime.presenter.Presenter
import com.slack.circuit.runtime.screen.Screen
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import me.tatarka.inject.annotations.Inject

@Inject
class ReelsPresenter(
    private val repository: ReelsRepository
) : Presenter<ReelsState> {

    @Composable
    override fun present(): ReelsState {
        val scope = rememberCoroutineScope()
        var reels by remember { mutableStateOf(ImmutableList<Reel>()) }
        var loading by remember { mutableStateOf(true) }
        var feedError by remember { mutableStateOf<String?>(null) }
        var nextCursor by remember { mutableStateOf<String?>(null) }
        var pendingLikes by remember { mutableStateOf(emptySet<Long>()) }
        val viewed = remember { mutableSetOf<Long>() }
        var actionError by remember { mutableStateOf<String?>(null) }
        var commentsReelId by remember { mutableStateOf<Long?>(null) }
        var comments by remember { mutableStateOf(ImmutableList<ReelComment>()) }
        var commentsLoading by remember { mutableStateOf(false) }
        var commentsError by remember { mutableStateOf<String?>(null) }
        var commentCursor by remember { mutableStateOf<String?>(null) }
        var draft by remember { mutableStateOf("") }
        var sending by remember { mutableStateOf(false) }
        var pendingDeletes by remember { mutableStateOf(emptySet<Long>()) }
        var commentsGeneration by remember { mutableStateOf(0) }

        fun updateReel(id: Long, transform: (Reel) -> Reel) {
            reels = ImmutableList(reels.map { if (it.id == id) transform(it) else it })
        }

        suspend fun loadFeed(cursor: String?) {
            loading = true
            feedError = null
            try {
                val result = repository.getFeed(cursor)
                reels =
                    ImmutableList((if (cursor == null) result.data else reels + result.data).distinctBy { it.id })
                nextCursor = result.nextCursor?.takeUnless { it == cursor }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                feedError = e.localizedMessage()
            } finally {
                loading = false
            }
        }

        fun loadComments() {
            val id = commentsReelId ?: return
            if (commentsLoading) return
            val generation = commentsGeneration
            val cursor = commentCursor
            commentsLoading = true
            commentsError = null
            scope.launch {
                try {
                    val page = repository.getComments(reelId = id, cursor = cursor)
                    if (generation == commentsGeneration) {
                        comments = ImmutableList((comments + page.data).distinctBy { it.id })
                        commentCursor = page.nextCursor?.takeUnless { it == cursor }
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    if (generation == commentsGeneration) commentsError = e.localizedMessage()
                } finally {
                    if (generation == commentsGeneration) commentsLoading = false
                }
            }
        }

        LaunchedEffect(Unit) { loadFeed(null) }

        return ReelsState(
            reels = reels,
            isLoading = loading,
            feedError = feedError,
            hasMore = nextCursor != null,
            pendingLikes = pendingLikes,
            commentsReelId = commentsReelId,
            comments = comments,
            isLoadingComments = commentsLoading,
            commentsError = commentsError,
            hasMoreComments = commentCursor != null,
            commentDraft = draft,
            isSendingComment = sending,
            pendingDeletes = pendingDeletes,
            actionError = actionError,
        ) { event ->
            when (event) {
                ReelsEvent.LoadMore -> if (!loading) {
                    val cursor = if (reels.isEmpty()) null else nextCursor
                    if (cursor != null || reels.isEmpty()) {
                        loading = true
                        scope.launch { loadFeed(cursor) }
                    }
                }

                is ReelsEvent.Viewed -> if (viewed.add(event.reelId)) scope.launch {
                    try {
                        repository.recordView(event.reelId)
                    } catch (e: CancellationException) {
                        throw e
                    } catch (_: Exception) {
                        viewed.remove(event.reelId)
                    }
                }

                is ReelsEvent.ToggleLike -> {
                    val reel = reels.firstOrNull { it.id == event.reelId }
                    if (reel != null && reel.id !in pendingLikes) {
                        pendingLikes = pendingLikes + reel.id
                        scope.launch {
                            try {
                                val result =
                                    repository.setLiked(reelId = reel.id, isLiked = !reel.isLiked)
                                updateReel(reel.id) {
                                    it.copy(
                                        likeCount = result.likeCount,
                                        isLiked = result.isLiked
                                    )
                                }
                            } catch (e: CancellationException) {
                                throw e
                            } catch (e: Exception) {
                                actionError = e.localizedMessage()
                            } finally {
                                pendingLikes = pendingLikes - reel.id
                            }
                        }
                    }
                }

                is ReelsEvent.OpenComments -> {
                    commentsGeneration++
                    commentsReelId = event.reelId
                    comments = ImmutableList()
                    commentCursor = null
                    commentsLoading = false
                    draft = ""
                    sending = false
                    loadComments()
                }

                ReelsEvent.CloseComments -> {
                    commentsGeneration++
                    commentsReelId = null
                }

                ReelsEvent.LoadComments -> loadComments()
                is ReelsEvent.ChangeDraft -> draft = event.value.take(1000)
                ReelsEvent.SendComment -> {
                    val id = commentsReelId
                    val body = draft.trim()
                    if (id != null && body.isNotEmpty() && !sending) {
                        val generation = commentsGeneration
                        sending = true
                        scope.launch {
                            try {
                                val comment = repository.addComment(reelId = id, body = body)
                                updateReel(id) { it.copy(commentCount = it.commentCount + 1) }
                                if (generation == commentsGeneration) {
                                    comments =
                                        ImmutableList((listOf(comment) + comments).distinctBy { it.id })
                                    draft = ""
                                }
                            } catch (e: CancellationException) {
                                throw e
                            } catch (e: Exception) {
                                actionError = e.localizedMessage()
                            } finally {
                                if (generation == commentsGeneration) sending = false
                            }
                        }
                    }
                }

                is ReelsEvent.DeleteComment -> {
                    val id = commentsReelId
                    val comment = comments.firstOrNull { it.id == event.commentId }
                    if (id != null && comment?.canDelete == true && comment.id !in pendingDeletes) {
                        val generation = commentsGeneration
                        pendingDeletes = pendingDeletes + comment.id
                        scope.launch {
                            try {
                                repository.deleteComment(reelId = id, commentId = comment.id)
                                updateReel(id) {
                                    it.copy(
                                        commentCount = (it.commentCount - 1).coerceAtLeast(
                                            0
                                        )
                                    )
                                }
                                if (generation == commentsGeneration) {
                                    comments =
                                        ImmutableList(comments.filterNot { it.id == comment.id })
                                }
                            } catch (e: CancellationException) {
                                throw e
                            } catch (e: Exception) {
                                actionError = e.localizedMessage()
                            } finally {
                                pendingDeletes = pendingDeletes - comment.id
                            }
                        }
                    }
                }

                is ReelsEvent.Share -> scope.launch {
                    try {
                        val result = repository.recordShare(event.reelId)
                        updateReel(event.reelId) { it.copy(shareCount = result.shareCount) }
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        actionError = e.localizedMessage()
                    }
                }
            }
        }
    }
}

@Inject
class ReelsPresenterFactory(
    private val presenter: () -> ReelsPresenter,
) : Presenter.Factory {
    override fun create(
        screen: Screen,
        navigator: Navigator,
        context: CircuitContext
    ): Presenter<*>? =
        if (screen is ReelsScreen) presenter() else null
}
