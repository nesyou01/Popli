package com.nesyou.popli.ui.profile.components

import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView

@Composable
internal actual fun PolicyHtmlView(document: String, modifier: Modifier, onOpenLink: (String) -> Unit) {
    val openLink by rememberUpdatedState(onOpenLink)
    key(document) {
        AndroidView(
            modifier = modifier,
            factory = { context ->
                WebView(context).apply {
                    webViewClient = object : WebViewClient() {
                        override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                            val url = request.url.toString()
                            if (url.startsWith("https://localhost/#")) return false
                            openLink(url)
                            return true
                        }
                    }
                    settings.javaScriptEnabled = false
                    settings.allowFileAccess = false
                    settings.allowContentAccess = false
                    loadDataWithBaseURL("https://localhost/", document, "text/html", "UTF-8", null)
                }
            },
            onRelease = { it.destroy() },
        )
    }
}
