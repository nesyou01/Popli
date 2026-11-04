package com.nesyou.popli.ui.home.overlays

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.PagingData
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.nesyou.popli.domain.home.models.Category
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.categories_empty
import com.nesyou.popli.resources.categories_load_failed
import com.nesyou.popli.resources.category_selection_hint
import com.nesyou.popli.resources.ic_package
import com.nesyou.popli.resources.retry
import com.nesyou.popli.resources.select_category
import com.nesyou.popli.ui.core.components.AppBottomSheet
import com.nesyou.popli.ui.core.components.AsyncImage
import com.nesyou.popli.ui.home.components.SellSelectionItem
import com.nesyou.popli.ui.home.components.sellCategoriesLoadingSkeleton
import com.slack.circuit.overlay.Overlay
import com.slack.circuit.overlay.OverlayNavigator
import kotlinx.coroutines.flow.Flow
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

internal data class SellCategoryResult(val category: Category? = null)

internal class SellCategoryOverlay(
    private val categories: Flow<PagingData<Category>>,
    private val selectedId: Long?,
) : Overlay<SellCategoryResult> {

    @Composable
    override fun Content(navigator: OverlayNavigator<SellCategoryResult>) {
        val items = categories.collectAsLazyPagingItems()

        AppBottomSheet(
            onDismissRequest = { navigator.finish(SellCategoryResult()) },
        ) {
            Text(
                text = stringResource(Res.string.select_category),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 4.dp),
                textAlign = TextAlign.Center,
            )

            Text(
                text = stringResource(Res.string.category_selection_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, bottom = 16.dp),
                textAlign = TextAlign.Center,
            )

            LazyColumn(
                modifier = Modifier.fillMaxWidth().heightIn(max = 480.dp).selectableGroup(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                val refresh = items.loadState.refresh
                if (refresh is LoadState.Loading && items.itemCount == 0) {
                    sellCategoriesLoadingSkeleton()
                } else if (refresh is LoadState.Error) {
                    item(key = "refresh") {
                        CategoryLoadError(onRetry = items::retry)
                    }
                } else if (refresh is LoadState.NotLoading && items.itemCount == 0) {
                    item(key = "empty") {
                        Text(
                            text = stringResource(Res.string.categories_empty),
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                items(
                    count = items.itemCount,
                    key = items.itemKey { it.id },
                ) { index ->
                    val category = items[index] ?: return@items
                    SellSelectionItem(
                        label = category.name,
                        selected = category.id == selectedId,
                        onClick = { navigator.finish(SellCategoryResult(category = category)) },
                        leadingContent = {
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                            ) {
                                if (category.iconUrl.isNotBlank()) {
                                    AsyncImage(
                                        model = category.iconUrl,
                                        modifier = Modifier.padding(8.dp).size(24.dp),
                                        contentScale = ContentScale.Fit,
                                    )
                                } else {
                                    Icon(
                                        painter = painterResource(Res.drawable.ic_package),
                                        contentDescription = null,
                                        modifier = Modifier.padding(8.dp).size(28.dp),
                                        tint = MaterialTheme.colorScheme.primary,
                                    )
                                }
                            }
                        },
                    )
                }
                val append = items.loadState.append
                if (refresh is LoadState.NotLoading) {
                    when (append) {
                        is LoadState.Loading -> sellCategoriesLoadingSkeleton(count = 2, keyPrefix = "categoryAppend")
                        is LoadState.Error -> item(key = "append") {
                            CategoryLoadError(onRetry = items::retry)
                        }
                        is LoadState.NotLoading -> Unit
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryLoadError(onRetry: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = stringResource(Res.string.categories_load_failed),
            color = MaterialTheme.colorScheme.error,
        )
        TextButton(onClick = onRetry) {
            Text(stringResource(Res.string.retry))
        }
    }
}
