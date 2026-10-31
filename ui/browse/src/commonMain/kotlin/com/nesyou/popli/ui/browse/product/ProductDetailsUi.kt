package com.nesyou.popli.ui.browse.product

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nesyou.popli.domain.catalog.models.ProductSeller
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.add_to_cart
import com.nesyou.popli.resources.product_description
import com.nesyou.popli.resources.product_title
import com.nesyou.popli.ui.browse.components.AuctionDescriptionSection
import com.nesyou.popli.ui.browse.components.DetailBottomActionBar
import com.nesyou.popli.ui.browse.components.DetailGallery
import com.nesyou.popli.ui.browse.components.DetailScaffold
import com.nesyou.popli.ui.browse.components.ProductQuestionsSection
import com.nesyou.popli.ui.browse.components.ProductReviewsSection
import com.nesyou.popli.ui.browse.components.ProductSellerSection
import com.nesyou.popli.ui.browse.components.ProductShippingSection
import com.nesyou.popli.ui.browse.components.ProductSummarySection
import com.nesyou.popli.ui.navigation.ProductDetailsScreen
import com.slack.circuit.runtime.CircuitContext
import com.slack.circuit.runtime.screen.Screen
import com.slack.circuit.runtime.ui.Ui
import com.slack.circuit.runtime.ui.ui
import me.tatarka.inject.annotations.Inject
import org.jetbrains.compose.resources.stringResource

@Inject
class ProductDetailsUiFactory : Ui.Factory {
    override fun create(screen: Screen, context: CircuitContext): Ui<*>? =
        if (screen is ProductDetailsScreen) ui<ProductDetailsState> { state, modifier ->
            ProductDetailsUi(state = state, modifier = modifier)
        } else null
}

@Composable
internal fun ProductDetailsUi(state: ProductDetailsState, modifier: Modifier = Modifier) {
    var selectedPhoto by rememberSaveable { mutableStateOf(0) }
    var showAllReviews by rememberSaveable { mutableStateOf(false) }
    val listState = rememberLazyListState()

    DetailScaffold(
        modifier = modifier,
        title = stringResource(Res.string.product_title),
        favorite = state.favorite,
        favoriteEnabled = true,
        listState = listState,
        onBack = { state.eventSink(ProductDetailsEvent.Back) },
        onShare = { },
        onFavorite = { state.eventSink(ProductDetailsEvent.ToggleFavorite) },
        bottomBar = {
            DetailBottomActionBar(
                actionLabel = Res.string.add_to_cart,
                favoriteEnabled = true,
                favorite = state.favorite,
                onFavorite = { state.eventSink(ProductDetailsEvent.ToggleFavorite) },
                onAction = {},
            )
        },
    ) { padding ->
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(bottom = 24.dp),
        ) {
            item(key = "gallery") {
                Column {
                    DetailGallery(
                        photos = sampleProductPhotos,
                        selected = selectedPhoto,
                        onSelected = { selectedPhoto = it })
                }
            }
            item(key = "summary") {
                ProductSummarySection(
                    state = state,
                    onPurchase = {},
                    onSizeGuide = {}
                )
            }
            item(key = "seller") { ProductSellerSection(seller = sampleProductSeller) }
            item(key = "description") {
                AuctionDescriptionSection(
                    description = stringResource(
                        Res.string.product_description
                    )
                )
            }
            item(key = "reviews") {
                ProductReviewsSection(
                    showAll = showAllReviews,
                    onViewAll = { showAllReviews = true })
            }
            item(key = "shipping") { ProductShippingSection() }
            item(key = "questions") { ProductQuestionsSection() }
        }
    }
}

private val sampleProductPhotos =
    listOf("01", "07", "13", "19", "25", "31", "04", "10").map { angle ->
        "https://images.stockx.com/360/Air-Jordan-4-Retro-White-Thunder/Images/Air-Jordan-4-Retro-White-Thunder/Lv2/img$angle.jpg?w=1000&q=85"
    }

private val sampleProductSeller = ProductSeller(
    id = 1,
    name = "sneakerz",
    username = "sneakerz",
    avatarUrl = "https://i.pravatar.cc/120?img=13",
    isVerified = true,
    rating = 4.9,
    reviewCount = 312,
    createdAt = "2023-01-01",
)

