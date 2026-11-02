package com.nesyou.popli.ui.core.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.nesyou.popli.ui.core.utils.currentLoadingManager

//
// Created by Youness Lagmah on 10/13/26.
//

@Composable
fun AppButton(
    onClick: () -> Unit,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit
) {
    val isLoading = currentLoadingManager.isLoading

    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp),
        shape = MaterialTheme.shapes.small,
        contentPadding = PaddingValues(),
        content = {
            if (isLoading) {
                CircularWavyProgressIndicator(
                    color = MaterialTheme.colorScheme.onPrimary,
                    trackColor = MaterialTheme.colorScheme.primaryContainer.copy(0.5F),
                    modifier = Modifier.size(35.dp),
                    trackStroke = LOADING_STROKE,
                    stroke = LOADING_STROKE
                )
            } else {
                content()
            }
        },
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            disabledContentColor = MaterialTheme.colorScheme.onPrimary,
            disabledContainerColor = MaterialTheme.colorScheme.primary
        )
    )
}


private val LOADING_STROKE = Stroke(
    width = 10F,
    cap = StrokeCap.Round,
)
