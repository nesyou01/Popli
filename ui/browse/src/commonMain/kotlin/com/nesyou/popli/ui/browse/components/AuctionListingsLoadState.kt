package com.nesyou.popli.ui.browse.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.auctions_load_failed
import com.nesyou.popli.ui.common.components.ErrorState
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun AuctionListingsLoadState(
    loadState: LoadState,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when (loadState) {
        is LoadState.Loading -> Box(
            modifier = modifier.fillMaxWidth().padding(vertical = 24.dp),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator()
        }
        is LoadState.Error -> ErrorState(
            onRetry = onRetry,
            modifier = modifier,
            description = stringResource(Res.string.auctions_load_failed),
        )
        is LoadState.NotLoading -> Unit
    }
}
