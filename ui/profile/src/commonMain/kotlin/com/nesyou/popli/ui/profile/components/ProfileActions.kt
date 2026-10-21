package com.nesyou.popli.ui.profile.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.ic_add
import com.nesyou.popli.resources.ic_store
import com.nesyou.popli.resources.list_an_item
import com.nesyou.popli.resources.my_shop
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ProfileActions(onAction: (StringResource) -> Unit) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Button(
            onClick = { onAction(Res.string.list_an_item) },
            modifier = Modifier.weight(1f),
            shape = MaterialTheme.shapes.small,
            contentPadding = PaddingValues(12.dp)
        ) {
            IconLabel(
                icon = Res.drawable.ic_add,
                label = Res.string.list_an_item
            )

            Spacer(Modifier.width(6.dp))

            Text(
                text = stringResource(Res.string.list_an_item),
                style = MaterialTheme.typography.labelMedium
            )
        }

        FilledTonalButton(
            onClick = { onAction(Res.string.my_shop) },
            modifier = Modifier.weight(1f),
            shape = MaterialTheme.shapes.small,
            contentPadding = PaddingValues(12.dp),
            colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            )
        ) {
            IconLabel(
                icon = Res.drawable.ic_store,
                label = Res.string.my_shop
            )

            Spacer(Modifier.width(6.dp))

            Text(
                text = stringResource(Res.string.my_shop),
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}
