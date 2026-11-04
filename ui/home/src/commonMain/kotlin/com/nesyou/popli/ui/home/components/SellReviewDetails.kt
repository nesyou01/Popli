package com.nesyou.popli.ui.home.components

import androidx.compose.runtime.Composable
import com.nesyou.popli.domain.sell.models.SellingMethod
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.ic_document
import com.nesyou.popli.resources.ic_shield_check
import com.nesyou.popli.resources.morocco
import com.nesyou.popli.resources.review_hint
import com.nesyou.popli.resources.review_publish
import com.nesyou.popli.resources.selling_policy_notice
import com.nesyou.popli.ui.home.sell.SellState

@Composable
internal fun SellReviewDetails(state: SellState) {
    SellHeading(
        icon = Res.drawable.ic_document,
        title = Res.string.review_publish,
        subtitle = Res.string.review_hint,
    )
    SellReview(
        title = state.textFields.title.text.toString(),
        coverPhoto = state.photos.firstOrNull()?.bytes,
        category = state.category,
        condition = conditionLabel(state.condition),
        auction = state.sellingMethod == SellingMethod.Auction,
        price = state.textFields.price.text.toString(),
        increment = state.textFields.increment.text.toString(),
        start = state.start,
        end = state.end,
        shipping = state.shipping,
        weight = state.textFields.weight.text.toString(),
        dimensions = state.textFields.dimensions.text.toString(),
        region = org.jetbrains.compose.resources.stringResource(Res.string.morocco),
    )
    state.selectedCategory?.attributes?.forEach { attribute ->
        state.textFields.attributes[attribute.key]?.text?.toString()?.takeIf { it.isNotBlank() }?.let { value ->
            androidx.compose.material3.Text(text = "${attribute.label}: $value")
        }
    }
    SellNotice(text = Res.string.selling_policy_notice, icon = Res.drawable.ic_shield_check)
}
