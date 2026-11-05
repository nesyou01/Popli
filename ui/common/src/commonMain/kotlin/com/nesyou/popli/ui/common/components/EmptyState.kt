package com.nesyou.popli.ui.common.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.empty_state_description
import com.nesyou.popli.resources.empty_state_illustration
import com.nesyou.popli.resources.empty_state_title
import com.nesyou.popli.resources.ic_refresh
import com.nesyou.popli.resources.refresh
import com.nesyou.popli.ui.core.components.MediumLayout
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun EmptyState(
    modifier: Modifier = Modifier,
    onRefresh: (() -> Unit)? = null,
    title: String = stringResource(Res.string.empty_state_title),
    description: String = stringResource(Res.string.empty_state_description),
    actionLabel: String = stringResource(Res.string.refresh),
    illustration: DrawableResource = Res.drawable.empty_state_illustration,
) {
    MediumLayout(
        modifier = modifier.padding(24.dp),
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 420.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Image(
                painter = painterResource(illustration),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .widthIn(max = 250.dp)
                    .fillMaxWidth(0.8f)
                    .aspectRatio(1f),
            )

            Spacer(Modifier.height(20.dp))

            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.height(12.dp))

            Text(
                text = description,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )

            if (onRefresh != null) {
                Spacer(Modifier.height(28.dp))

                Button(
                    onClick = onRefresh,
                    modifier = Modifier.widthIn(max = 240.dp).fillMaxWidth(0.85f).height(56.dp),
                    shape = MaterialTheme.shapes.medium,
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_refresh),
                        contentDescription = null,
                        modifier = Modifier.size(24.dp),
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(text = actionLabel, style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}
