package com.nesyou.popli.ui.browse.details

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.nesyou.popli.domain.auction.repositories.AuctionRepository
import com.nesyou.popli.domain.discussions.models.ProductQuestion
import com.nesyou.popli.domain.discussions.repositories.DiscussionsRepository
import com.nesyou.popli.domain.models.ImmutableList
import com.nesyou.popli.ui.common.components.rememberScreenData
import com.nesyou.popli.ui.common.utils.localizedMessage
import com.nesyou.popli.ui.navigation.AuctionDetailsScreen
import com.slack.circuit.retained.rememberRetained
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.Navigator
import com.slack.circuit.runtime.presenter.Presenter
import com.slack.circuit.runtime.screen.Screen
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import me.tatarka.inject.annotations.Assisted
import me.tatarka.inject.annotations.Inject

@Inject
class AuctionDetailsPresenter(
    @Assisted private val navigator: Navigator,
    @Assisted private val auctionId: String,
    private val repository: AuctionRepository,
    private val discussionsRepository: DiscussionsRepository,
) : Presenter<AuctionDetailsState> {
    @Composable
    override fun present(): AuctionDetailsState {
        val auctionData = rememberScreenData(key1 = auctionId) { repository.getAuction(auctionId = auctionId) }
        var favoriteOverride by rememberRetained(auctionId) { mutableStateOf<Boolean?>(null) }
        val auction = auctionData.data?.let { details ->
            favoriteOverride?.let { details.copy(isFavorited = it) } ?: details
        }
        val loadError by produceState<String?>(initialValue = null, key1 = auctionData.error) {
            value = auctionData.error?.localizedMessage()
        }
        var actionError by remember { mutableStateOf<String?>(null) }
        var updatingFavorite by remember { mutableStateOf(false) }
        var viewRecorded by rememberRetained(auctionId) { mutableStateOf(false) }
        var questions by remember { mutableStateOf(ImmutableList<ProductQuestion>()) }
        var loadingQuestions by remember { mutableStateOf(false) }
        var questionsError by remember { mutableStateOf<String?>(null) }
        var nextPage by remember { mutableStateOf(1) }
        var hasMoreQuestions by remember { mutableStateOf(true) }
        val scope = rememberCoroutineScope()

        suspend fun loadQuestions(productId: Long) {
            if (loadingQuestions || !hasMoreQuestions) return
            loadingQuestions = true
            questionsError = null
            try {
                val page = discussionsRepository.getQuestions(productId = productId, page = nextPage, perPage = 10)
                questions = ImmutableList((questions + page.data).distinctBy { it.id })
                nextPage = page.currentPage + 1
                hasMoreQuestions = page.hasNextPage
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                questionsError = e.localizedMessage()
            } finally {
                loadingQuestions = false
            }
        }

        LaunchedEffect(auction?.productId) {
            val details = auction ?: return@LaunchedEffect
            loadQuestions(productId = details.productId)
        }

        LaunchedEffect(auction?.id) {
            if (auction == null || viewRecorded) return@LaunchedEffect
            try {
                repository.recordView(auctionId = auctionId)
                viewRecorded = true
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
            }
        }

        return AuctionDetailsState(
            auction = auction,
            isLoading = auctionData.isLoading,
            error = actionError ?: if (auctionData.hasError) loadError else null,
            isUpdatingFavorite = updatingFavorite,
            questions = questions,
            isLoadingQuestions = loadingQuestions,
            questionsError = questionsError,
            hasMoreQuestions = hasMoreQuestions,
        ) { event ->
            when (event) {
                AuctionDetailsEvent.Back -> navigator.pop()
                AuctionDetailsEvent.Retry -> auctionData.retry()
                AuctionDetailsEvent.LoadQuestions -> auction?.let { details ->
                    scope.launch { loadQuestions(productId = details.productId) }
                }
                AuctionDetailsEvent.ToggleFavorite -> {
                    val details = auction
                    if (details != null && !updatingFavorite) {
                        updatingFavorite = true
                        scope.launch {
                            actionError = null
                            try {
                                val favorite = !details.isFavorited
                                repository.setFavorite(auctionId = auctionId, isFavorite = favorite)
                                favoriteOverride = favorite
                            } catch (e: CancellationException) {
                                throw e
                            } catch (e: Exception) {
                                actionError = e.localizedMessage()
                            } finally {
                                updatingFavorite = false
                            }
                        }
                    }
                }
            }
        }
    }
}

@Inject
class AuctionDetailsPresenterFactory(
    private val presenter: (Navigator, String) -> AuctionDetailsPresenter,
) : Presenter.Factory {
    override fun create(
        screen: Screen,
        navigator: Navigator,
        context: CircuitContext,
    ): Presenter<*>? = when (screen) {
        is AuctionDetailsScreen -> presenter(navigator, screen.auctionId)
        else -> null
    }
}
