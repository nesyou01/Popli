package com.nesyou.popli.ui.profile.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler

@Composable
internal fun PolicyHtml(body: String, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val fontSize = MaterialTheme.typography.bodyLarge.fontSize.value
    val document = """
        <!doctype html><html><head>
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <meta http-equiv="Content-Security-Policy" content="default-src 'none'; style-src 'unsafe-inline'">
        <style>
        body { background: ${colors.surface.cssColor()}; color: ${colors.onSurface.cssColor()};
          font-family: sans-serif; font-size: ${fontSize}px; line-height: 1.6; padding: 8px 16px; margin: 0;
          overflow-wrap: anywhere; }
        a { color: ${colors.primary.cssColor()}; } h1,h2,h3 { line-height: 1.3; }
        </style></head><body>$body</body></html>
    """.trimIndent()
    val uriHandler = LocalUriHandler.current

    PolicyHtmlView(
        document = document,
        modifier = modifier,
        onOpenLink = { url ->
            try {
                uriHandler.openUri(url)
            } catch (_: Exception) {
            }
        },
    )
}

private fun Color.cssColor(): String =
    "rgb(${(red * 255).toInt()},${(green * 255).toInt()},${(blue * 255).toInt()})"

@Composable
internal expect fun PolicyHtmlView(
    document: String,
    modifier: Modifier = Modifier,
    onOpenLink: (String) -> Unit,
)
