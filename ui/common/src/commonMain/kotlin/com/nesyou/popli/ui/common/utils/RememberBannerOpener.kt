package com.nesyou.popli.ui.common.utils

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalUriHandler
import com.nesyou.popli.domain.banners.models.Banner
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.banner_link_unavailable
import com.nesyou.popli.ui.core.components.LocalSnackbarHostState
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString

@Composable
fun rememberBannerOpener(): (Banner) -> Unit {
    val uriHandler = LocalUriHandler.current
    val snackbar = LocalSnackbarHostState.current
    val scope = rememberCoroutineScope()
    return remember(uriHandler, snackbar, scope) {
        { banner ->
            bannerDestination(banner.destinationUrl)?.let { destination ->
                try {
                    uriHandler.openUri(destination)
                } catch (_: IllegalArgumentException) {
                    scope.launch {
                        snackbar.showSnackbar(getString(Res.string.banner_link_unavailable))
                    }
                }
            }
        }
    }
}
