package com.nesyou.popli.ui.home.home

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.paging.PagingData
import com.nesyou.popli.domain.home.models.AuctionFeed
import com.nesyou.popli.domain.home.models.Category
import com.nesyou.popli.domain.home.models.Home
import com.nesyou.popli.domain.home.models.HomeFeedItem
import com.nesyou.popli.domain.models.ImmutableList
import com.slack.circuit.runtime.CircuitUiEvent
import com.slack.circuit.runtime.CircuitUiState
import kotlinx.coroutines.flow.Flow

@Stable
data class HomeState(
    val feed: Flow<PagingData<HomeFeedItem>>,
    val favorites: Map<String, Boolean> = emptyMap(),
    val feedError: String? = null,
    val data: Home? = null,
    val categories: ImmutableList<Category>? = null,
    val selectedCategoryId: String? = null,
    val hasHomeError: Boolean = false,
    val hasCategoriesError: Boolean = false,
    val eventSink: (HomeEvent) -> Unit,
) : CircuitUiState

@Immutable
sealed interface HomeEvent : CircuitUiEvent {
    data class CategorySelected(val id: String?) : HomeEvent

    data class SeeAllAuctions(val feed: AuctionFeed, val name: String) : HomeEvent
    data class OpenAuction(val id: Long) : HomeEvent
    data class OpenProduct(val product: HomeFeedItem) : HomeEvent
    data class FavoriteChanged(val product: HomeFeedItem, val favorite: Boolean) : HomeEvent
    data object Retry : HomeEvent
}
