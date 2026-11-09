package com.nesyou.popli.ui.profile.support

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.nesyou.popli.domain.support.models.SupportArticle
import com.nesyou.popli.domain.support.models.SupportHome
import com.nesyou.popli.domain.support.models.SupportTopicDetails
import com.nesyou.popli.domain.support.repositories.SupportRepository
import com.nesyou.popli.ui.navigation.HelpSupportScreen
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.Navigator
import com.slack.circuit.runtime.presenter.Presenter
import com.slack.circuit.runtime.screen.Screen
import kotlinx.coroutines.CancellationException
import me.tatarka.inject.annotations.Assisted
import me.tatarka.inject.annotations.Inject

@Inject
class HelpSupportPresenter(
    @Assisted private val navigator: Navigator,
    private val repository: SupportRepository,
) : Presenter<HelpSupportState> {
    @Composable
    override fun present(): HelpSupportState {
        var home by remember { mutableStateOf<SupportHome?>(null) }
        var isLoading by remember { mutableStateOf(true) }
        var hasError by remember { mutableStateOf(false) }
        var attempt by remember { mutableIntStateOf(0) }
        var topicSlug by rememberSaveable { mutableStateOf<String?>(null) }
        var articleSlug by rememberSaveable { mutableStateOf<String?>(null) }
        var topicAttempt by remember { mutableIntStateOf(0) }
        var articleAttempt by remember { mutableIntStateOf(0) }
        var topic by remember(topicSlug) { mutableStateOf<SupportTopicDetails?>(null) }
        var isLoadingTopic by remember(topicSlug) { mutableStateOf(topicSlug != null) }
        var hasTopicError by remember(topicSlug) { mutableStateOf(false) }
        var article by remember(articleSlug) { mutableStateOf<SupportArticle?>(null) }
        var isLoadingArticle by remember(articleSlug) { mutableStateOf(articleSlug != null) }
        var hasArticleError by remember(articleSlug) { mutableStateOf(false) }

        LaunchedEffect(attempt) {
            isLoading = true
            hasError = false
            try {
                home = repository.getSupport()
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                hasError = true
            } finally {
                isLoading = false
            }
        }
        LaunchedEffect(topicSlug, topicAttempt) {
            val slug = topicSlug ?: return@LaunchedEffect
            isLoadingTopic = true
            hasTopicError = false
            try {
                topic = repository.getTopic(slug = slug)
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                hasTopicError = true
            } finally {
                isLoadingTopic = false
            }
        }
        LaunchedEffect(articleSlug, articleAttempt) {
            val slug = articleSlug ?: return@LaunchedEffect
            isLoadingArticle = true
            hasArticleError = false
            try {
                article = repository.getArticle(slug = slug)
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                hasArticleError = true
            } finally {
                isLoadingArticle = false
            }
        }

        return HelpSupportState(
            home = home,
            isLoading = isLoading,
            hasError = hasError,
            selectedTopicSlug = topicSlug,
            topic = topic,
            isLoadingTopic = isLoadingTopic,
            hasTopicError = hasTopicError,
            selectedArticleSlug = articleSlug,
            article = article,
            isLoadingArticle = isLoadingArticle,
            hasArticleError = hasArticleError,
        ) { event ->
            when (event) {
                HelpSupportEvent.Back -> when {
                    articleSlug != null -> articleSlug = null
                    topicSlug != null -> topicSlug = null
                    else -> navigator.pop()
                }
                HelpSupportEvent.Retry -> if (!isLoading) attempt++
                is HelpSupportEvent.OpenTopic -> {
                    articleSlug = null
                    topicSlug = event.slug
                }
                HelpSupportEvent.RetryTopic -> if (!isLoadingTopic) topicAttempt++
                is HelpSupportEvent.OpenArticle -> if (topicSlug != null) articleSlug = event.slug
                HelpSupportEvent.RetryArticle -> if (!isLoadingArticle) articleAttempt++
                HelpSupportEvent.CloseDetails -> {
                    articleSlug = null
                    topicSlug = null
                }
            }
        }
    }
}

@Inject
class HelpSupportPresenterFactory(
    private val presenter: (Navigator) -> HelpSupportPresenter,
) : Presenter.Factory {
    override fun create(screen: Screen, navigator: Navigator, context: CircuitContext): Presenter<*>? =
        if (screen is HelpSupportScreen) presenter(navigator) else null
}
