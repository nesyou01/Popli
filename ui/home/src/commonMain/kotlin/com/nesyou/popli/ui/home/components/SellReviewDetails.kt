package com.nesyou.popli.ui.home.components

import androidx.compose.runtime.Composable
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.ic_document
import com.nesyou.popli.resources.ic_shield_check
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
        title = state.title,
        coverPhoto = state.photos.firstOrNull(),
        category = state.category,
        condition = state.condition,
        auction = state.auction,
        price = state.price,
        increment = state.increment,
        start = state.start,
        end = state.end,
        shipping = state.shipping,
        weight = state.weight,
        dimensions = state.dimensions,
        region = state.region,
    )
    SellNotice(text = Res.string.selling_policy_notice, icon = Res.drawable.ic_shield_check)
}
