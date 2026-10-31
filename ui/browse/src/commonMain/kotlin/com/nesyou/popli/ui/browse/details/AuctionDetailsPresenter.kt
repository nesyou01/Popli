package com.nesyou.popli.ui.browse.details

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.nesyou.popli.domain.auction.models.AuctionDetails
import com.nesyou.popli.domain.auction.repositories.AuctionRepository
import com.nesyou.popli.domain.discussions.models.ProductQuestion
import com.nesyou.popli.domain.discussions.repositories.DiscussionsRepository
import com.nesyou.popli.domain.models.ImmutableList
import com.nesyou.popli.ui.common.utils.localizedMessage
import com.nesyou.popli.ui.navigation.AuctionDetailsScreen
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
    @Assisted private val auctionId: Long,
    private val repository: AuctionRepository,
    private val discussionsRepository: DiscussionsRepository,
) : Presenter<AuctionDetailsState> {
    @Composable
    override fun present(): AuctionDetailsState {
        var auction by remember { mutableStateOf<AuctionDetails?>(null) }
        var loading by remember { mutableStateOf(true) }
        var error by remember { mutableStateOf<String?>(null) }
        var attempt by remember { mutableStateOf(0) }
        var updatingFavorite by remember { mutableStateOf(false) }
        var viewRecorded by remember { mutableStateOf(false) }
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

        LaunchedEffect(auctionId, attempt) {
            loading = true
            error = null
            try {
                auction = repository.getAuction(auctionId = auctionId)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                error = e.localizedMessage()
            } finally {
                loading = false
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
            isLoading = loading,
            error = error,
            isUpdatingFavorite = updatingFavorite,
            questions = questions,
            isLoadingQuestions = loadingQuestions,
            questionsError = questionsError,
            hasMoreQuestions = hasMoreQuestions,
        ) { event ->
            when (event) {
                AuctionDetailsEvent.Back -> navigator.pop()
                AuctionDetailsEvent.Retry -> attempt++
                AuctionDetailsEvent.LoadQuestions -> auction?.let { details ->
                    scope.launch { loadQuestions(productId = details.productId) }
                }
                AuctionDetailsEvent.ToggleFavorite -> {
                    val details = auction
                    if (details != null && !updatingFavorite) {
                        updatingFavorite = true
                        scope.launch {
                            error = null
                            try {
                                val favorite = !details.isFavorited
                                repository.setFavorite(auctionId = auctionId, isFavorite = favorite)
                                auction = details.copy(isFavorited = favorite)
                            } catch (e: CancellationException) {
                                throw e
                            } catch (e: Exception) {
                                error = e.localizedMessage()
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
    private val presenter: (Navigator, Long) -> AuctionDetailsPresenter,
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
