package com.nesyou.popli.ui.browse.components

import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.answer_receipt
import com.nesyou.popli.resources.answer_release
import com.nesyou.popli.resources.answer_shipping
import com.nesyou.popli.resources.question_receipt
import com.nesyou.popli.resources.question_release
import com.nesyou.popli.resources.question_shipping
import com.nesyou.popli.resources.questions_count
import com.nesyou.popli.resources.show_less
import com.nesyou.popli.resources.three_days_ago
import com.nesyou.popli.resources.two_days_ago
import com.nesyou.popli.resources.view_all
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun AuctionQuestionsSection() {
    var allQuestions by rememberSaveable { mutableStateOf(false) }

    DetailSection {
        DetailHeading(
            text = stringResource(Res.string.questions_count),
            action =
                stringResource(
                    if (allQuestions) Res.string.show_less else Res.string.view_all
                ),
            onClick = { allQuestions = !allQuestions },
        )
        DetailQuestion(
            name = "amine.s",
            question = stringResource(Res.string.question_release),
            answer = stringResource(Res.string.answer_release),
            time = stringResource(Res.string.two_days_ago),
        )
        HorizontalDivider(
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = .35f)
        )
        DetailQuestion(
            name = "layla.ma",
            question = stringResource(Res.string.question_shipping),
            answer = stringResource(Res.string.answer_shipping),
            time = stringResource(Res.string.three_days_ago),
        )
        if (allQuestions)
            DetailQuestion(
                name = "omar.k",
                question = stringResource(Res.string.question_receipt),
                answer = stringResource(Res.string.answer_receipt),
                time = stringResource(Res.string.three_days_ago),
            )
    }
}
