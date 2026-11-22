package com.nesyou.popli.ui.home.sell

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import com.nesyou.popli.domain.catalog.models.ProductCondition
import com.nesyou.popli.domain.home.models.Category
import com.nesyou.popli.domain.models.ImmutableList
import com.nesyou.popli.domain.sell.models.CreatedListing
import com.nesyou.popli.domain.sell.models.ListingMedia
import com.nesyou.popli.domain.sell.models.SellingMethod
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
    val selectedCategory: Category? = null,
    val condition: ProductCondition? = null,
    val sellingMethod: SellingMethod? = null,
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
    val categoryId: String? get() = selectedCategory?.id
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
    data object MediaFailed : SellEvent
    data class MediaLoadingChanged(val loading: Boolean) : SellEvent
    data class AttributeChanged(val key: String, val value: String) : SellEvent
    data class SellingMethodChanged(val value: SellingMethod) : SellEvent
    data class StartChanged(val value: Long) : SellEvent
    data class EndChanged(val value: Long) : SellEvent
    data class PhotosSelected(val photos: List<ListingMedia>) : SellEvent
    data class RemovePhoto(val index: Int) : SellEvent
    data class ShippingChanged(val value: Boolean) : SellEvent
}
