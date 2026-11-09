package com.nesyou.popli.ui.profile.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.close
import com.nesyou.popli.resources.email_us
import com.nesyou.popli.resources.support_email_unavailable
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun SupportEmailContact(email: String, modifier: Modifier = Modifier) {
    val uriHandler = LocalUriHandler.current
    var openFailed by remember { mutableStateOf(false) }

    SupportEmailPrompt(
        email = email,
        modifier = modifier,
        onEmail = {
            try { uriHandler.openUri("mailto:$email") }
            catch (_: Exception) { openFailed = true }
        },
    )

    if (openFailed) {
        AlertDialog(
            onDismissRequest = { openFailed = false },
            title = { Text(stringResource(Res.string.email_us)) },
            text = { Text(stringResource(Res.string.support_email_unavailable, email)) },
            confirmButton = { TextButton(onClick = { openFailed = false }) { Text(stringResource(Res.string.close)) } },
        )
    }
}
