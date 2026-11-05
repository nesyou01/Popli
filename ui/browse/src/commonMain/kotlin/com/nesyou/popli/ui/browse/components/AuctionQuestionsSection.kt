package com.nesyou.popli.ui.browse.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.questions_total
import com.nesyou.popli.resources.view_all
import com.nesyou.popli.ui.browse.details.AuctionDetailsEvent
import com.nesyou.popli.ui.browse.details.AuctionDetailsState
import com.nesyou.popli.ui.common.components.ErrorState
import com.nesyou.popli.ui.common.utils.formatRelativeDate
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun AuctionQuestionsSection(state: AuctionDetailsState) {
    DetailSection {
        DetailHeading(
            text = stringResource(
                Res.string.questions_total,
                state.auction?.questionsCount ?: 0
            )
        )
        state.questions.forEach { question ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                DetailAvatar(
                    name = question.user.username ?: question.user.name,
                    avatarUrl = question.user.avatarUrl,
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    DetailCaption(text = question.user.username ?: question.user.name)
                    Text(text = question.body)
                    question.createdAt?.let { DetailCaption(text = formatRelativeDate(value = it)) }
                }
            }
        }

        if (state.isLoadingQuestions) CircularProgressIndicator()
        state.questionsError?.let { message ->
            ErrorState(
                description = message,
                onRetry = { state.eventSink(AuctionDetailsEvent.LoadQuestions) },
            )
        }
        if (!state.isLoadingQuestions && state.hasMoreQuestions && state.questionsError == null) {
            TextButton(onClick = { state.eventSink(AuctionDetailsEvent.LoadQuestions) }) {
                Text(text = stringResource(Res.string.view_all))
            }
        }
    }
}
