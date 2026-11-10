package com.nesyou.popli.ui.auth.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.ic_check_circle
import com.nesyou.popli.resources.validation_letter
import com.nesyou.popli.resources.validation_min_length
import com.nesyou.popli.resources.validation_numbers
import com.nesyou.popli.ui.common.validation.PasswordStrength
import com.nesyou.popli.ui.common.validation.Validator
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

//
// Created by Youness Lagmah on 10/16/26.
//

@Composable
internal fun ColumnScope.PasswordValidation(
    modifier: Modifier = Modifier,
    password: String,
    isVisible: Boolean
) {
    AnimatedVisibility(isVisible) {
        val strength =
            remember(password) { Validator.passwordStrength(password) }

        Column(
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = modifier.fillMaxWidth().padding(bottom = 12.dp)
        ) {
            ValidationRow(
                text = stringResource(Res.string.validation_numbers),
                isValid = strength.contains(PasswordStrength.Digit)
            )

            ValidationRow(
                text = stringResource(Res.string.validation_letter),
                isValid = strength.contains(PasswordStrength.Letter)
            )

            ValidationRow(
                text = stringResource(Res.string.validation_min_length),
                isValid = strength.contains(PasswordStrength.Length)
            )
        }
    }
}

@Composable
private fun ValidationRow(text: String, isValid: Boolean) {
    val tint =
        animateColorAsState(if (isValid) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)

    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(Res.drawable.ic_check_circle),
            contentDescription = null,
            tint = tint.value,
            modifier = Modifier.size(18.dp)
        )

        Spacer(Modifier.width(6.dp))

        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Medium
        )
    }
}

