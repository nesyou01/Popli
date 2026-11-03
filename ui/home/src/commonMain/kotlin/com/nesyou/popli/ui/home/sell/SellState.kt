package com.nesyou.popli.ui.home.sell

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import com.nesyou.popli.domain.catalog.models.ProductCondition
import com.nesyou.popli.domain.home.models.Category
import com.nesyou.popli.domain.sell.models.CreatedListing
import com.nesyou.popli.domain.sell.models.ListingMedia
import com.slack.circuit.runtime.CircuitUiEvent
import com.slack.circuit.runtime.CircuitUiState
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.persistentListOf
import kotlin.time.Clock

@Stable
data class SellState(
    val step: Int = 1,
    val textFields: SellTextFields = SellTextFields(),
    val categoryId: Long? = null,
    val categories: PersistentList<Category> = persistentListOf(),
    val categoriesLoading: Boolean = false,
    val categoriesFailed: Boolean = false,
    val condition: ProductCondition = ProductCondition.LikeNew,
    val auction: Boolean = true,
    val start: Long = Clock.System.now().toEpochMilliseconds() + 3600000L,
    val end: Long = start + 7 * 86400000L,
    val photos: PersistentList<ListingMedia> = persistentListOf(),
    val shipping: Boolean = true,
    val isPublishing: Boolean = false,
    val isReadingMedia: Boolean = false,
    val createdListing: CreatedListing? = null,
    val error: SellError? = null,
    val serverMessage: String? = null,
    val eventSink: (SellEvent) -> Unit,
) : CircuitUiState {
    val selectedCategory: Category? get() = categories.firstOrNull { it.id == categoryId }
    val category: String get() = selectedCategory?.name.orEmpty()
    val canContinue: Boolean
        get() = !isPublishing && !isReadingMedia && when (step) {
            1 -> validItemDetails()
            3 -> deliveryOrNull() != null
            4 -> pricingOrNull(Clock.System.now()) != null
            5 -> toListing(Clock.System.now()) != null
            else -> true
        }
}

enum class SellError { InvalidDraft, Media, Publish }

@Immutable
sealed interface SellEvent : CircuitUiEvent {
    data object Back : SellEvent
    data object Continue : SellEvent
    data object Done : SellEvent
    data object RetryCategories : SellEvent
    data object MediaFailed : SellEvent
    data class MediaLoadingChanged(val loading: Boolean) : SellEvent
    data class CategoryChanged(val id: Long) : SellEvent
    data class AttributeChanged(val key: String, val value: String) : SellEvent
    data class ConditionChanged(val value: ProductCondition) : SellEvent
    data class AuctionChanged(val value: Boolean) : SellEvent
    data class StartChanged(val value: Long) : SellEvent
    data class EndChanged(val value: Long) : SellEvent
    data class PhotosSelected(val photos: List<ListingMedia>) : SellEvent
    data class RemovePhoto(val index: Int) : SellEvent
    data class ShippingChanged(val value: Boolean) : SellEvent
}
