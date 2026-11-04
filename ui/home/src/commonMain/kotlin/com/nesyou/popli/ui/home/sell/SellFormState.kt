package com.nesyou.popli.ui.home.sell

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.nesyou.popli.domain.catalog.models.ProductCondition
import com.nesyou.popli.domain.home.models.Category
import com.nesyou.popli.domain.models.ImmutableList
import com.nesyou.popli.domain.sell.models.CreateListing
import com.nesyou.popli.domain.sell.models.CreatedListing
import com.nesyou.popli.domain.sell.models.ListingMedia
import com.nesyou.popli.ui.core.utils.currentTimeMillis
import com.nesyou.popli.ui.home.controllers.SellValidationController
import com.nesyou.popli.ui.home.models.SellInput
import com.nesyou.popli.ui.home.models.SellTextFields
import com.nesyou.popli.ui.home.utils.isValidUpload
import com.nesyou.popli.ui.home.utils.toListing
import com.slack.circuit.runtime.Navigator
import kotlin.time.Clock

internal class SellFormState {
    var step by mutableIntStateOf(1)
    var categoryId by mutableStateOf<Long?>(null)
    var categories by mutableStateOf(ImmutableList<Category>())
    var categoriesLoading by mutableStateOf(false)
    var categoriesFailed by mutableStateOf(false)
    var categoryAttempt by mutableIntStateOf(0)
    var condition by mutableStateOf<ProductCondition?>(null)
    var auction by mutableStateOf(true)
    var start by mutableLongStateOf(currentTimeMillis() + 3600000L)
    var end by mutableLongStateOf(start + 7 * 86400000L)
    var photos by mutableStateOf(ImmutableList<ListingMedia>())
    var shipping by mutableStateOf(true)
    var isPublishing by mutableStateOf(false)
    var isReadingMedia by mutableStateOf(false)
    var createdListing by mutableStateOf<CreatedListing?>(null)
    var error by mutableStateOf<SellError?>(null)
    var serverMessage by mutableStateOf<String?>(null)
    val validation = SellValidationController()

    val textFields = SellTextFields()

    fun state(
        eventSink: (SellEvent) -> Unit,
    ): SellState = SellState(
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
        eventSink = eventSink,
    )

    fun onTextChanged(values: Map<SellInput, String>, previous: Map<SellInput, String>?) {
        values.forEach { (field, text) -> validation.onTextChanged(field = field, text = text) }
        if (previous != null && previous != values && !isPublishing && createdListing == null) {
            error = null
            serverMessage = null
        }
    }


    fun onCategoryChanged(id: Long?) {
        if (id != categoryId && categories.any { it.id == id }) {
            textFields.attributes.clear()
            textFields.attributes.putAll(
                categories.first { it.id == id }.attributes
                    .associate { it.key to TextFieldState() }
            )
            validation.resetAttributes()
            categoryId = id
            validation.clear(SellInput.Category)
        }
    }


    fun onConditionChanged(value: ProductCondition?) {
        condition = value ?: return
        validation.clear(SellInput.Condition)
    }

    fun onEvent(
        event: SellEvent,
        navigator: Navigator,
        onPublish: (CreateListing) -> Unit,
        onShowCategories: () -> Unit,
        onShowConditions: () -> Unit,
    ) {
        if (isPublishing) return
        if (createdListing != null && event != SellEvent.Back && event != SellEvent.Done) return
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
            SellEvent.ShowConditions -> onShowConditions()
            SellEvent.ShowCategories -> onShowCategories()
            SellEvent.RetryCategories -> if (!categoriesLoading) categoryAttempt++
            SellEvent.Continue -> {
                val input = state(eventSink = {})

                if (!validation.validateStep(input)) {
                    if (step == 5) step = validation.firstInvalidStep() ?: step
                    return
                }
                if (step == 5 && !isReadingMedia) {
                    val listing = input.toListing(Clock.System.now())
                    if (listing == null) {
                        error = SellError.InvalidDraft
                    } else {
                        isPublishing = true
                        onPublish(listing)
                    }
                } else if (input.canContinue && step < 5) {
                    step++
                }
            }

            is SellEvent.AttributeChanged ->
                textFields.attributes[event.key]?.setTextAndPlaceCursorAtEnd(
                    event.value.take(255)
                )

            is SellEvent.AuctionChanged -> auction = event.value
            is SellEvent.StartChanged -> start = event.value
            is SellEvent.EndChanged -> end = event.value
            is SellEvent.PhotosSelected -> {
                validation.clear(SellInput.Photos)
                if (event.photos.all { it.isValidUpload() }) {
                    photos = ImmutableList(photos + event.photos.take(10 - photos.size))
                } else {
                    error = SellError.Media
                }
            }

            is SellEvent.RemovePhoto -> photos =
                ImmutableList(photos.filterIndexed { index, _ -> index != event.index })

            is SellEvent.ShippingChanged -> shipping = event.value
            is SellEvent.MediaLoadingChanged -> isReadingMedia = event.loading
            SellEvent.MediaFailed -> error = SellError.Media
        }

    }
}
