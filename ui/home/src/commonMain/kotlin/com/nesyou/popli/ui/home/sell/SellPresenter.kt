package com.nesyou.popli.ui.home.sell

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.retain.retain
import androidx.compose.runtime.snapshotFlow
import androidx.paging.PagingDataEvent
import androidx.paging.PagingDataPresenter
import androidx.paging.cachedIn
import com.nesyou.popli.data.core.exceptions.ApiException
import com.nesyou.popli.data.home.paging.CategoryPager
import com.nesyou.popli.domain.home.models.Category
import com.nesyou.popli.domain.sell.models.CreateListing
import com.nesyou.popli.domain.sell.models.CreatedListing
import com.nesyou.popli.domain.sell.repositories.SellRepository
import com.nesyou.popli.ui.common.utils.localizedMessage
import com.nesyou.popli.ui.core.components.LocalSnackbarHostState
import com.nesyou.popli.ui.core.utils.LoadingManager
import com.nesyou.popli.ui.core.utils.currentLoadingManager
import com.nesyou.popli.ui.home.models.SellInput
import com.nesyou.popli.ui.home.overlays.SellCategoryOverlay
import com.nesyou.popli.ui.home.overlays.SellConditionOverlay
import com.nesyou.popli.ui.navigation.SellScreen
import com.slack.circuit.overlay.LocalOverlayHost
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.Navigator
import com.slack.circuit.runtime.presenter.Presenter
import com.slack.circuit.runtime.screen.Screen
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import me.tatarka.inject.annotations.Assisted
import me.tatarka.inject.annotations.Inject

@Inject
class SellPresenter(
    @Assisted private val navigator: Navigator,
    private val categoryPager: CategoryPager,
    private val sellRepository: SellRepository,
) : Presenter<SellState> {

    @Composable
    override fun present(): SellState {
        val scope = rememberCoroutineScope()
        val overlayHost = LocalOverlayHost.current
        val form = retain { SellFormState() }
        val loadingManager = currentLoadingManager
        val snackbarHostState = LocalSnackbarHostState.current

        val categories = remember(categoryPager, scope) {
            categoryPager().flow.cachedIn(scope)
        }

        LaunchedEffect(categories) {
            val prefetcher = object : PagingDataPresenter<Category>(mainContext = coroutineContext) {
                override suspend fun presentPagingDataEvent(event: PagingDataEvent<Category>) = Unit
            }
            categories.collectLatest(prefetcher::collectFrom)
        }

        LaunchedEffect(form.textFields) {
            var previous: Map<SellInput, String>? = null

            snapshotFlow {
                form.textFields.inputs()
                    .mapValues { it.value.text.toString() }
            }.collect { values ->
                form.onTextChanged(values = values, previous = previous)
                previous = values
            }
        }

        return form.state { event ->
            form.onEvent(
                event = event,
                navigator = navigator,
                onShowConditions = {
                    scope.launch {
                        val result =
                            overlayHost.show(SellConditionOverlay(selected = form.condition))

                        form.onConditionChanged(result.condition)
                    }
                },
                onShowCategories = {
                    scope.launch {
                        val result = overlayHost.show(
                            SellCategoryOverlay(
                                categories = categories,
                                selectedId = form.categoryId,
                            )
                        )

                        form.onCategoryChanged(result.category)
                    }
                },
                onPublish = { listing ->
                    scope.launch {
                        publish(
                            listing = listing,
                            loadingManager = loadingManager,
                            snackbarHostState = snackbarHostState,
                            onCreated = {
                                form.createdListing = it
                                form.step = 6
                            },
                            onFailure = {
                                form.error = SellError.Publish
                                form.serverMessage = it
                            },
                            onFinished = { form.isPublishing = false },
                        )
                    }
                },
            )
        }
    }

    private suspend fun publish(
        listing: CreateListing,
        loadingManager: LoadingManager,
        snackbarHostState: SnackbarHostState,
        onCreated: (CreatedListing) -> Unit,
        onFailure: (String?) -> Unit,
        onFinished: () -> Unit,
    ) {
        var failure: Exception? = null
        try {
            loadingManager.withLoading {
                onCreated(sellRepository.createListing(listing))
            }
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            onFailure((exception as? ApiException)?.message)
            failure = exception
        } finally {
            onFinished()
        }
        failure?.let { snackbarHostState.showSnackbar(it.localizedMessage()) }
    }
}

@Inject
class SellPresenterFactory(private val presenter: (Navigator) -> SellPresenter) :
    Presenter.Factory {
    override fun create(
        screen: Screen,
        navigator: Navigator,
        context: CircuitContext
    ): Presenter<*>? =
        if (screen is SellScreen) presenter(navigator) else null
}
