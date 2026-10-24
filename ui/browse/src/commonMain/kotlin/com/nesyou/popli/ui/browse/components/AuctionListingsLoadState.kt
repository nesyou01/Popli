package com.nesyou.popli.ui.browse.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.auctions_load_failed
import com.nesyou.popli.resources.retry
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun AuctionListingsLoadState(
    loadState: LoadState,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        when (loadState) {
            is LoadState.Loading -> CircularProgressIndicator()
            is LoadState.Error -> {
                Text(
                    text = stringResource(Res.string.auctions_load_failed),
                    style = MaterialTheme.typography.bodyMedium,
                )
                TextButton(onClick = onRetry) {
                    Text(stringResource(Res.string.retry))
                }
            }
            is LoadState.NotLoading -> Unit
        }
    }
}
