package com.nesyou.popli.ui.home.sell

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.retain.retain
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import com.nesyou.popli.data.core.exceptions.ApiException
import com.nesyou.popli.domain.catalog.models.ProductCondition
import com.nesyou.popli.domain.home.models.Category
import com.nesyou.popli.domain.home.repositories.HomeRepository
import com.nesyou.popli.domain.sell.models.CreateListing
import com.nesyou.popli.domain.sell.models.CreatedListing
import com.nesyou.popli.domain.sell.models.ListingMedia
import com.nesyou.popli.domain.sell.repositories.SellRepository
import com.nesyou.popli.ui.common.utils.localizedMessage
import com.nesyou.popli.ui.core.components.LocalSnackbarHostState
import com.nesyou.popli.ui.core.utils.LoadingManager
import com.nesyou.popli.ui.core.utils.currentLoadingManager
import com.nesyou.popli.ui.home.controllers.SellValidationController
import com.nesyou.popli.ui.home.models.SellInput
import com.nesyou.popli.ui.home.models.SellTextFields
import com.nesyou.popli.ui.home.utils.isValidUpload
import com.nesyou.popli.ui.home.utils.toListing
import com.nesyou.popli.ui.navigation.SellScreen
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.Navigator
import com.slack.circuit.runtime.presenter.Presenter
import com.slack.circuit.runtime.screen.Screen
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import me.tatarka.inject.annotations.Assisted
import me.tatarka.inject.annotations.Inject
import kotlin.time.Clock

@Inject
class SellPresenter(
    @Assisted private val navigator: Navigator,
    private val homeRepository: HomeRepository,
    private val sellRepository: SellRepository,
) : Presenter<SellState> {
    @Composable
    override fun present(): SellState {
        val scope = rememberCoroutineScope()
        var step by remember { mutableIntStateOf(1) }
        var categoryId by remember { mutableStateOf<Long?>(null) }
        var categories by remember { mutableStateOf(persistentListOf<Category>()) }
        var categoriesLoading by remember { mutableStateOf(false) }
        var categoriesFailed by remember { mutableStateOf(false) }
        var categoryAttempt by remember { mutableIntStateOf(0) }
        var condition by remember { mutableStateOf(ProductCondition.LikeNew) }
        var auction by remember { mutableStateOf(true) }
        var start by remember {
            mutableLongStateOf(
                Clock.System.now().toEpochMilliseconds() + 3600000L
            )
        }
        var end by remember { mutableLongStateOf(start + 7 * 86400000L) }
        var photos by remember { mutableStateOf(persistentListOf<ListingMedia>()) }
        var shipping by remember { mutableStateOf(true) }
        var isPublishing by remember { mutableStateOf(false) }
        var isReadingMedia by remember { mutableStateOf(false) }
        var createdListing by remember { mutableStateOf<CreatedListing?>(null) }
        var error by remember { mutableStateOf<SellError?>(null) }
        var serverMessage by remember { mutableStateOf<String?>(null) }
        val loadingManager = currentLoadingManager
        val snackbarHostState = LocalSnackbarHostState.current
        var textFields by retain { mutableStateOf(SellTextFields()) }
        val validation = remember { SellValidationController() }

        LaunchedEffect(homeRepository, categoryAttempt) {
            categoriesLoading = true
            categoriesFailed = false
            try {
                categories = homeRepository.getCategories().toPersistentList()
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                categoriesFailed = true
            } finally {
                categoriesLoading = false
            }
        }


        LaunchedEffect(textFields) {
            var previous: Map<SellInput, String>? = null
            snapshotFlow {
                textFields.inputs().mapValues { it.value.text.toString() }
            }.collect { values ->
                values.forEach { (field, text) -> validation.onTextChanged(field = field, text = text) }
                if (previous != null && previous != values && !isPublishing && createdListing == null) {
                    error = null
                    serverMessage = null
                }
                previous = values
            }
        }

        return SellState(
            step = step,
            textFields = textFields,
            validation = validation,
            categoryId = categoryId,
            categories = categories,
            categoriesLoading = categoriesLoading,
            categoriesFailed = categoriesFailed,
            condition = condition,
            auction = auction,
            start = start,
            end = end,
            photos = photos,
            shipping = shipping,
            isPublishing = isPublishing,
            isReadingMedia = isReadingMedia,
            createdListing = createdListing,
            error = error,
            serverMessage = serverMessage,
        ) { event ->
            if (isPublishing) return@SellState
            if (createdListing != null && event != SellEvent.Back && event != SellEvent.Done) return@SellState
            if (event !is SellEvent.MediaLoadingChanged && event != SellEvent.RetryCategories) {
                error = null
                serverMessage = null
            }
            when (event) {
                SellEvent.Back -> {
                    if (step == 1 || createdListing != null) navigator.pop()
                    else step--
                }

                SellEvent.Done -> navigator.pop()
                SellEvent.RetryCategories -> if (!categoriesLoading) categoryAttempt++
                SellEvent.Continue -> {
                    val input = SellState(
                        step = step,
                        textFields = textFields,
                        validation = validation,
                        categoryId = categoryId,
                        categories = categories,
                        condition = condition,
                        auction = auction,
                        start = start,
                        end = end,
                        photos = photos,
                        shipping = shipping,
                        isReadingMedia = isReadingMedia,
                        eventSink = {},
                    )
                    if (!validation.validateStep(input)) {
                        if (step == 5) step = validation.firstInvalidStep() ?: step
                        return@SellState
                    }
                    if (step == 5 && !isReadingMedia) {
                        val listing = input.toListing(Clock.System.now())
                        if (listing == null) {
                            error = SellError.InvalidDraft
                        } else {
                            isPublishing = true
                            scope.launch {
                                publish(
                                    listing = listing,
                                    loadingManager = loadingManager,
                                    snackbarHostState = snackbarHostState,
                                    onCreated = {
                                        createdListing = it
                                        step = 6
                                    },
                                    onFailure = {
                                        error = SellError.Publish
                                        serverMessage = it
                                    },
                                    onFinished = { isPublishing = false },
                                )
                            }
                        }
                    } else if (input.canContinue && step < 5) {
                        step++
                    }
                }

                is SellEvent.CategoryChanged -> {
                    if (event.id != categoryId && categories.any { it.id == event.id }) {
                        textFields = textFields.copy(
                            attributes = categories.first { it.id == event.id }.attributes
                                .associate { it.key to TextFieldState() },
                        )
                        validation.resetAttributes()
                        categoryId = event.id
                    }
                }

                is SellEvent.AttributeChanged ->
                    textFields.attributes[event.key]?.setTextAndPlaceCursorAtEnd(
                        event.value.take(
                            255
                        )
                    )

                is SellEvent.ConditionChanged -> condition = event.value
                is SellEvent.AuctionChanged -> auction = event.value
                is SellEvent.StartChanged -> start = event.value
                is SellEvent.EndChanged -> end = event.value
                is SellEvent.PhotosSelected -> {
                    if (event.photos.all { it.isValidUpload() }) {
                        photos = (photos + event.photos.take(10 - photos.size)).toPersistentList()
                    } else {
                        error = SellError.Media
                    }
                }

                is SellEvent.RemovePhoto -> photos =
                    photos.filterIndexed { index, _ -> index != event.index }.toPersistentList()

                is SellEvent.ShippingChanged -> shipping = event.value
                is SellEvent.MediaLoadingChanged -> isReadingMedia = event.loading
                SellEvent.MediaFailed -> error = SellError.Media
            }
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
