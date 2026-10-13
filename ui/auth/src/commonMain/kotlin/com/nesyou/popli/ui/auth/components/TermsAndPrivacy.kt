package com.nesyou.popli.ui.auth.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.LinkInteractionListener
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.and
import com.nesyou.popli.resources.by_creating
import com.nesyou.popli.resources.privacy_policy
import com.nesyou.popli.resources.terms_of_service
import org.jetbrains.compose.resources.stringResource

//
// Created by Youness Lagmah on 10/13/26.
//

@Composable
internal fun TermsAndPrivacyText(
    modifier: Modifier = Modifier,
    clickableTextColor: Color = MaterialTheme.colorScheme.primary,
    style: TextStyle = MaterialTheme.typography.bodyMedium,
    clickableStyle: TextStyle = MaterialTheme.typography.bodyMedium.copy(
        color = clickableTextColor,
        fontWeight = FontWeight.Medium,
        textDecoration = TextDecoration.None
    ),
    onTermsClicked: () -> Unit,
    onPrivacyClicked: () -> Unit,
) {
    val linkInteractionListener = remember {
        LinkInteractionListener {
            if (it is LinkAnnotation.Clickable) {
                when (it.tag) {
                    TERMS_TAG -> onTermsClicked()
                    PRIVACY_TAG -> onPrivacyClicked()
                }
            }
        }
    }

    Text(
        buildAnnotatedString {
            append(stringResource(Res.string.by_creating))
            withLink(
                LinkAnnotation.Clickable(
                    TERMS_TAG,
                    linkInteractionListener = linkInteractionListener
                )
            ) {
                withStyle(clickableStyle.toSpanStyle()) {
                    append(stringResource(Res.string.terms_of_service))
                }
            }
            append(' ')
            append(stringResource(Res.string.and))
            append(' ')

            withLink(
                LinkAnnotation.Clickable(
                    PRIVACY_TAG,
                    linkInteractionListener = linkInteractionListener
                )
            ) {
                withStyle(clickableStyle.toSpanStyle()) {
                    append(stringResource(Res.string.privacy_policy))
                }
            }

            append('.')
        },
        style = style,
        modifier = modifier,
        textAlign = TextAlign.Center
    )
}


private const val TERMS_TAG = "terms"
private const val PRIVACY_TAG = "privacy"
