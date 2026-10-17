package com.nesyou.popli.ui.auth.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.ic_apple
import com.nesyou.popli.resources.ic_facebook
import com.nesyou.popli.resources.ic_google
import com.nesyou.popli.resources.or_continue_with
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

//
// Created by Youness Lagmah on 10/17/26.
//

@Composable
internal fun SocialButtonsRow(
    onAppleClicked: () -> Unit,
    onGoogleClicked: () -> Unit,
    onFacebookClicked: () -> Unit
) {
    Column {
        OrDivider(stringResource(Res.string.or_continue_with))

        Spacer(Modifier.height(30.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SocialButton(
                modifier = Modifier.weight(1f),
                icon = Res.drawable.ic_apple,
                contentDescription = "Apple",
                tint = MaterialTheme.colorScheme.onSurface,
                onClick = onAppleClicked
            )

            SocialButton(
                modifier = Modifier.weight(1f),
                icon = Res.drawable.ic_google,
                contentDescription = "Google",
                onClick = onGoogleClicked
            )

            SocialButton(
                modifier = Modifier.weight(1f),
                icon = Res.drawable.ic_facebook,
                contentDescription = "Facebook",
                onClick = onFacebookClicked
            )
        }
    }
}

@Composable
private fun SocialButton(
    icon: DrawableResource,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = Color.Unspecified
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(52.dp),
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(2.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = contentDescription,
            modifier = Modifier.size(22.dp),
            tint = tint
        )
    }
}

