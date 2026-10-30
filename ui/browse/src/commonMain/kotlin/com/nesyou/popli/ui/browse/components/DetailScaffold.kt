package com.nesyou.popli.ui.browse.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.nesyou.popli.ui.core.utils.NoWindowInsets

@Composable
internal fun DetailScaffold(
    title: String,
    favorite: Boolean,
    favoriteEnabled: Boolean,
    listState: LazyListState,
    onBack: () -> Unit,
    onShare: () -> Unit,
    onFavorite: () -> Unit,
    modifier: Modifier = Modifier,
    bottomBar: @Composable () -> Unit,
    content: @Composable (PaddingValues) -> Unit,
) {
    val collapsed by remember(listState) {
        derivedStateOf { listState.firstVisibleItemIndex > 0 }
    }
    val showBottomBar by remember(listState) {
        derivedStateOf { listState.firstVisibleItemIndex > 1 }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Scaffold(
            contentWindowInsets = NoWindowInsets,
            bottomBar = { if (showBottomBar) bottomBar() },
            content = content,
        )
        DetailToolbar(
            title = title,
            collapsed = collapsed,
            favorite = favorite,
            favoriteEnabled = favoriteEnabled,
            onBack = onBack,
            onShare = onShare,
            onFavorite = onFavorite,
        )
    }
}
