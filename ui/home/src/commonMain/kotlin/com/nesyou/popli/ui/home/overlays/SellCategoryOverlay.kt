package com.nesyou.popli.ui.home.overlays

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.nesyou.popli.domain.home.models.Category
import com.nesyou.popli.domain.models.ImmutableList
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.category_selection_hint
import com.nesyou.popli.resources.ic_package
import com.nesyou.popli.resources.select_category
import com.nesyou.popli.ui.core.components.AppBottomSheet
import com.nesyou.popli.ui.core.components.AsyncImage
import com.nesyou.popli.ui.home.components.SellSelectionItem
import com.slack.circuit.overlay.Overlay
import com.slack.circuit.overlay.OverlayNavigator
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

internal data class SellCategoryResult(val categoryId: Long? = null)

internal class SellCategoryOverlay(
    private val categories: ImmutableList<Category>,
    private val selectedId: Long?,
) : Overlay<SellCategoryResult> {

    @Composable
    override fun Content(navigator: OverlayNavigator<SellCategoryResult>) {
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
                items(
                    items = categories,
                    key = { it.id }
                ) { category ->
                    SellSelectionItem(
                        label = category.name,
                        selected = category.id == selectedId,
                        onClick = { navigator.finish(SellCategoryResult(categoryId = category.id)) },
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
            }
        }
    }
}
