package com.nesyou.popli.ui.home.sell

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import com.nesyou.popli.domain.catalog.models.ProductCondition
import com.nesyou.popli.domain.home.models.Category
import com.nesyou.popli.domain.models.ImmutableList
import com.nesyou.popli.domain.sell.models.CreatedListing
import com.nesyou.popli.domain.sell.models.ListingMedia
import com.nesyou.popli.ui.core.utils.currentTimeMillis
import com.nesyou.popli.ui.home.controllers.SellValidationController
import com.nesyou.popli.ui.home.models.SellTextFields
import com.slack.circuit.runtime.CircuitUiEvent
import com.slack.circuit.runtime.CircuitUiState

@Stable
data class SellState(
    val step: Int = 1,
    val validation: SellValidationController = SellValidationController(),
    val textFields: SellTextFields = SellTextFields(),
    val categoryId: Long? = null,
    val categories: ImmutableList<Category> = ImmutableList(),
    val categoriesLoading: Boolean = false,
    val categoriesFailed: Boolean = false,
    val condition: ProductCondition = ProductCondition.LikeNew,
    val auction: Boolean = true,
    val start: Long = currentTimeMillis() + 3600000L,
    val end: Long = start + 7 * 86400000L,
    val photos: ImmutableList<ListingMedia> = ImmutableList(),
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
        get() = !isPublishing && !isReadingMedia

}

enum class SellError { InvalidDraft, Media, Publish }

@Immutable
sealed interface SellEvent : CircuitUiEvent {
    data object Back : SellEvent
    data object Continue : SellEvent
    data object Done : SellEvent
    data object ShowConditions : SellEvent
    data object ShowCategories : SellEvent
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
