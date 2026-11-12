package com.nesyou.popli.ui.profile.shop

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import com.nesyou.popli.domain.models.ImmutableList
import com.nesyou.popli.domain.user.models.Profile
import com.slack.circuit.runtime.CircuitUiEvent
import com.slack.circuit.runtime.CircuitUiState
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource

enum class ShopTab { Items, Auctions, Reviews, Sold }
enum class ShopFilter { All, Active, Sold, Drafts }
enum class ShopProductStatus { Active, Sold, Draft }

@Immutable
data class ShopProduct(
    val id: Long,
    val title: StringResource,
    val image: DrawableResource,
    val priceMinor: Long,
    val status: ShopProductStatus,
    val views: Int,
    val favorites: Int,
    val isAuction: Boolean = false,
)

@Stable
data class ShopState(
    val profile: Profile?,
    val tab: ShopTab,
    val filter: ShopFilter,
    val products: ImmutableList<ShopProduct>,
    val counts: ImmutableList<Int>,
    val eventSink: (ShopEvent) -> Unit,
) : CircuitUiState

@Immutable
sealed interface ShopEvent : CircuitUiEvent {
    data object Back : ShopEvent
    data object EditShop : ShopEvent
    data object ListItem : ShopEvent
    data class TabSelected(val tab: ShopTab) : ShopEvent
    data class FilterSelected(val filter: ShopFilter) : ShopEvent
}
