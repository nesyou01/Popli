package com.nesyou.popli.ui.common.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nesyou.popli.domain.user.models.Review
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.rating_value
import org.jetbrains.compose.resources.stringResource

@Composable
fun ReviewCard(review: Review) {
    OutlinedCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = review.reviewer.name ?: review.reviewer.username.orEmpty(),
                style = MaterialTheme.typography.titleSmall
            )
            Text(
                text = stringResource(Res.string.rating_value, review.rating),
                style = MaterialTheme.typography.bodyMedium
            )
            review.comment?.takeIf { it.isNotBlank() }?.let { comment ->
                Text(text = comment, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
