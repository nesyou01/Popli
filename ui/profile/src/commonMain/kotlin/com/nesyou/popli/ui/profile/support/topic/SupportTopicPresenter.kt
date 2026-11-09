package com.nesyou.popli.ui.profile.support.topic

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.nesyou.popli.domain.support.repositories.SupportRepository
import com.nesyou.popli.ui.common.components.rememberScreenData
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
        val topic = rememberScreenData(key1 = screen.slug) { repository.getTopic(slug = screen.slug) }
        var expandedSlug by rememberSaveable(screen.slug) { mutableStateOf<String?>(null) }
        val article = expandedSlug?.let { slug ->
            rememberScreenData(key1 = slug) { repository.getArticle(slug = slug) }
        }

        return SupportTopicState(
            title = topic.data?.topic?.title ?: screen.title,
            description = topic.data?.topic?.description ?: screen.description,
            email = screen.email?.takeIf { it.isNotBlank() },
            topic = topic.data,
            isLoading = topic.isLoading,
            hasError = topic.hasError,
            expandedSlug = expandedSlug,
            article = article?.data,
            isLoadingArticle = article?.isLoading == true,
            hasArticleError = article?.hasError == true,
        ) { event ->
            when (event) {
                SupportTopicEvent.Back -> navigator.pop()
                SupportTopicEvent.Retry -> topic.retry()
                is SupportTopicEvent.ToggleArticle -> expandedSlug = event.slug.takeUnless { it == expandedSlug }
                SupportTopicEvent.RetryArticle -> article?.retry()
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
