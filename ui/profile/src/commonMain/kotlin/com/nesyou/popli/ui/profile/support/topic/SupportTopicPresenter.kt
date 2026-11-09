package com.nesyou.popli.ui.profile.support.topic

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.nesyou.popli.domain.support.models.SupportArticle
import com.nesyou.popli.domain.support.models.SupportTopicDetails
import com.nesyou.popli.domain.support.repositories.SupportRepository
import com.nesyou.popli.ui.navigation.SupportTopicScreen
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.Navigator
import com.slack.circuit.runtime.presenter.Presenter
import com.slack.circuit.runtime.screen.Screen
import me.tatarka.inject.annotations.Assisted
import me.tatarka.inject.annotations.Inject

@Inject
class SupportTopicPresenter(
    @Assisted private val navigator: Navigator,
    @Assisted private val screen: SupportTopicScreen,
    private val repository: SupportRepository,
) : Presenter<SupportTopicState> {
    @Composable
    override fun present(): SupportTopicState {
        var topic by remember { mutableStateOf<SupportTopicDetails?>(null) }
        var isLoading by remember { mutableStateOf(true) }
        var hasError by remember { mutableStateOf(false) }
        var attempt by remember { mutableIntStateOf(0) }
        var expandedSlug by rememberSaveable { mutableStateOf<String?>(null) }
        var articleAttempt by remember { mutableIntStateOf(0) }
        var article by remember(expandedSlug) { mutableStateOf<SupportArticle?>(null) }
        var isLoadingArticle by remember(expandedSlug) { mutableStateOf(expandedSlug != null) }
        var hasArticleError by remember(expandedSlug) { mutableStateOf(false) }

        LaunchedEffect(screen.slug, attempt) {
            isLoading = true
            hasError = false
            try {
                topic = repository.getTopic(slug = screen.slug)
            } catch (_: Exception) {
                hasError = true
            } finally {
                isLoading = false
            }
        }
        
        LaunchedEffect(expandedSlug, articleAttempt) {
            val slug = expandedSlug ?: return@LaunchedEffect
            isLoadingArticle = true
            hasArticleError = false

            try {
                article = repository.getArticle(slug = slug)
            } catch (_: Exception) {
                hasArticleError = true
            } finally {
                isLoadingArticle = false
            }
        }
        return SupportTopicState(
            title = topic?.topic?.title ?: screen.title,
            description = topic?.topic?.description ?: screen.description,
            email = screen.email?.takeIf { it.isNotBlank() },
            topic = topic,
            isLoading = isLoading,
            hasError = hasError,
            expandedSlug = expandedSlug,
            article = article,
            isLoadingArticle = isLoadingArticle,
            hasArticleError = hasArticleError,
        ) { event ->
            when (event) {
                SupportTopicEvent.Back -> navigator.pop()
                SupportTopicEvent.Retry -> if (!isLoading) attempt++
                is SupportTopicEvent.ToggleArticle -> expandedSlug = event.slug.takeUnless { it == expandedSlug }
                SupportTopicEvent.RetryArticle -> if (!isLoadingArticle) articleAttempt++
            }
        }
    }
}

@Inject
class SupportTopicPresenterFactory(
    private val presenter: (Navigator, SupportTopicScreen) -> SupportTopicPresenter,
) : Presenter.Factory {
    override fun create(screen: Screen, navigator: Navigator, context: CircuitContext): Presenter<*>? =
        if (screen is SupportTopicScreen) presenter(navigator, screen) else null
}
