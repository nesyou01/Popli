package com.nesyou.popli.ui.profile.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.UIKitView
import kotlinx.cinterop.ExperimentalForeignApi
import platform.WebKit.WKNavigationAction
import platform.WebKit.WKNavigationActionPolicy
import platform.WebKit.WKNavigationActionPolicy.WKNavigationActionPolicyAllow
import platform.WebKit.WKNavigationActionPolicy.WKNavigationActionPolicyCancel
import platform.WebKit.WKNavigationDelegateProtocol
import platform.WebKit.WKNavigationTypeLinkActivated
import platform.WebKit.WKWebView
import platform.darwin.NSObject

@OptIn(ExperimentalForeignApi::class)
@Composable
internal actual fun PolicyHtmlView(document: String, modifier: Modifier, onOpenLink: (String) -> Unit) {
    val openLink by rememberUpdatedState(onOpenLink)
    val delegate = remember {
        object : NSObject(), WKNavigationDelegateProtocol {
            override fun webView(
                webView: WKWebView,
                decidePolicyForNavigationAction: WKNavigationAction,
                decisionHandler: (WKNavigationActionPolicy) -> Unit,
            ) {
                val url = decidePolicyForNavigationAction.request.URL?.absoluteString
                val isLocalAnchor = url?.contains('#') == true &&
                    url.substringBefore('#') == webView.URL?.absoluteString?.substringBefore('#')
                if (decidePolicyForNavigationAction.navigationType == WKNavigationTypeLinkActivated &&
                    url != null && !isLocalAnchor
                ) {
                    decisionHandler(WKNavigationActionPolicyCancel)
                    openLink(url)
                } else {
                    decisionHandler(WKNavigationActionPolicyAllow)
                }
            }
        }
    }
    key(document) {
        UIKitView(
            modifier = modifier,
            factory = {
                WKWebView().apply {
                    navigationDelegate = delegate
                    loadHTMLString(string = document, baseURL = null)
                }
            },
            onRelease = { it.stopLoading() },
        )
    }
}
