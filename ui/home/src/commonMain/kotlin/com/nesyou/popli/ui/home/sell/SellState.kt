package com.nesyou.popli.ui.home.sell

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import com.slack.circuit.runtime.CircuitUiEvent
import com.slack.circuit.runtime.CircuitUiState
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.persistentListOf

@Stable
data class SellState(
    val step: Int = 1,
    val title: String = "Air Jordan 1 Retro High",
    val description: String =
        "Original Air Jordan 1 in excellent condition. Worn only a few times, with original box.",
    val category: String = "Sneakers",
    val condition: String = "Like new",
    val auction: Boolean = true,
    val price: String = "500.00",
    val increment: String = "50.00",
    val start: Long = 1793527200000L,
    val end: Long = 1793959200000L,
    val photos: PersistentList<Int> = persistentListOf(0, 1, 2, 3),
    val shipping: Boolean = true,
    val weight: String = "1.2",
    val dimensions: String = "32 × 22 × 12",
    val region: String = "Morocco",
    val eventSink: (SellEvent) -> Unit,
) : CircuitUiState {
    val canContinue: Boolean
        get() =
            when (step) {
                1 -> title.isNotBlank() && description.isNotBlank() && photos.isNotEmpty()
                4 ->
                    (price.toDoubleOrNull() ?: 0.0) > 0 &&
                        (!auction || ((increment.toDoubleOrNull() ?: 0.0) > 0 && end > start))
                3 ->
                    !shipping ||
                        ((weight.toDoubleOrNull() ?: 0.0) > 0 &&
                            dimensions.split(Regex("[×xX*]")).let { parts ->
                                parts.size == 3 &&
                                    parts.all { (it.trim().toDoubleOrNull() ?: 0.0) > 0 }
                            })
                else -> true
            }
}

@Immutable
sealed interface SellEvent : CircuitUiEvent {
    data object Back : SellEvent

    data object Continue : SellEvent

    data object Done : SellEvent

    data class TitleChanged(val value: String) : SellEvent

    data class DescriptionChanged(val value: String) : SellEvent

    data class CategoryChanged(val value: String) : SellEvent

    data class ConditionChanged(val value: String) : SellEvent

    data class AuctionChanged(val value: Boolean) : SellEvent

    data class PriceChanged(val value: String) : SellEvent

    data class IncrementChanged(val value: String) : SellEvent

    data class StartChanged(val value: Long) : SellEvent

    data class EndChanged(val value: Long) : SellEvent

    data object AddPhoto : SellEvent

    data class RemovePhoto(val id: Int) : SellEvent

    data class ShippingChanged(val value: Boolean) : SellEvent

    data class WeightChanged(val value: String) : SellEvent

    data class DimensionsChanged(val value: String) : SellEvent

    data class RegionChanged(val value: String) : SellEvent
}
