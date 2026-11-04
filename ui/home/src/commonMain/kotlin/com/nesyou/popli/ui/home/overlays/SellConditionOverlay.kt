package com.nesyou.popli.ui.home.overlays

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.nesyou.popli.domain.catalog.models.ProductCondition
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.condition
import com.nesyou.popli.ui.core.components.AppBottomSheet
import com.nesyou.popli.ui.home.components.SellSelectionItem
import com.nesyou.popli.ui.home.components.conditionLabel
import com.slack.circuit.overlay.Overlay
import com.slack.circuit.overlay.OverlayNavigator
import org.jetbrains.compose.resources.stringResource

internal data class SellConditionResult(val condition: ProductCondition? = null)

internal class SellConditionOverlay(
    private val selected: ProductCondition?,
) : Overlay<SellConditionResult> {

    @Composable
    override fun Content(navigator: OverlayNavigator<SellConditionResult>) {
        AppBottomSheet(
            onDismissRequest = { navigator.finish(SellConditionResult()) },
        ) {
            Text(
                text = stringResource(Res.string.condition),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 16.dp),
                textAlign = TextAlign.Center,
            )

            LazyColumn(
                modifier = Modifier.fillMaxWidth().heightIn(max = 480.dp).selectableGroup(),
                contentPadding = PaddingValues(start = 24.dp, end = 24.dp, top = 8.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(
                    items = ProductCondition.entries,
                    key = { it.name }
                ) { condition ->
                    SellSelectionItem(
                        label = conditionLabel(condition),
                        selected = condition == selected,
                        onClick = { navigator.finish(SellConditionResult(condition = condition)) },
                    )
                }
            }
        }
    }
}
