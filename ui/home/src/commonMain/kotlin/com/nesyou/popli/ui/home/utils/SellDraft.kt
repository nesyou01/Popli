package com.nesyou.popli.ui.home.utils

import com.nesyou.popli.domain.sell.models.CreateListing
import com.nesyou.popli.domain.sell.models.ListingDelivery
import com.nesyou.popli.domain.sell.models.ListingMedia
import com.nesyou.popli.domain.sell.models.ListingPricing
import com.nesyou.popli.domain.sell.models.SellingMethod
import com.nesyou.popli.ui.home.sell.SellState
import kotlin.time.Instant

internal fun parsePriceMinor(value: String): Long? = SellValidator.parsePriceMinor(value)

internal fun ListingMedia.isValidUpload(): Boolean = bytes.isNotEmpty() && bytes.size <= 5 * 1024 * 1024 &&
    contentType in setOf("image/jpeg", "image/png", "image/webp") &&
    fileName.isNotBlank() && fileName.none { it in "\"\r\n\\/" }

internal fun SellState.pricingOrNull(now: Instant): ListingPricing? {
    if (!SellValidator.validate(state = this, now = now).isStepValid(4)) return null
    val amount = parsePriceMinor(textFields.price.text.toString()) ?: return null
    when (sellingMethod) {
        null -> return null
        SellingMethod.FixedPrice -> return ListingPricing.FixedPrice(amount)
        SellingMethod.Auction -> Unit
    }
    val incrementMinor = parsePriceMinor(textFields.increment.text.toString()) ?: return null
    return ListingPricing.Auction(
        startingPriceMinor = amount, minimumIncrementMinor = incrementMinor,
        startsAt = Instant.fromEpochMilliseconds(start), endsAt = Instant.fromEpochMilliseconds(end),
    )
}

internal fun SellState.deliveryOrNull(): ListingDelivery? {
    if (!shipping) return ListingDelivery.LocalPickup
    val weightKg = SellValidator.measurement(textFields.weight.text.toString(), 3, 99999.999) ?: return null
    val values = SellValidator.dimensions(textFields.dimensions.text.toString()) ?: return null
    return ListingDelivery.Shipping(weightKg = weightKg, lengthCm = values[0], widthCm = values[1], heightCm = values[2])
}

internal fun SellState.toListing(now: Instant): CreateListing? {
    if (!SellValidator.validate(state = this, now = now).isStepValid(5)) return null
    return CreateListing(
        categoryId = categoryId ?: return null, title = textFields.title.text.toString().trim(), description = textFields.description.text.toString().trim(),
        condition = condition ?: return null, pricing = pricingOrNull(now) ?: return null,
        images = photos, delivery = deliveryOrNull() ?: return null,
        attributes = selectedCategory!!.attributes.mapNotNull { definition ->
            textFields.attributes[definition.key]?.text?.toString()?.takeIf { it.isNotBlank() }?.let { definition.key to it }
        }.toMap(),
    )
}
