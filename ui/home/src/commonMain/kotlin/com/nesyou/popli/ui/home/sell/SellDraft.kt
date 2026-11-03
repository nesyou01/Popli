package com.nesyou.popli.ui.home.sell

import com.nesyou.popli.domain.home.models.CategoryAttribute
import com.nesyou.popli.domain.sell.models.CreateListing
import com.nesyou.popli.domain.sell.models.ListingDelivery
import com.nesyou.popli.domain.sell.models.ListingMedia
import com.nesyou.popli.domain.sell.models.ListingPricing
import kotlin.time.Instant

internal fun parsePriceMinor(value: String): Long? {
    val normalized = value.trim().replace(',', '.')
    if (!Regex("[0-9]+(\\.[0-9]{1,2})?").matches(normalized)) return null
    val parts = normalized.split('.')
    val whole = parts[0].toLongOrNull() ?: return null
    if (whole > 9999999999L) return null
    val fraction = parts.getOrNull(1)?.padEnd(2, '0')?.toLong() ?: 0
    return (whole * 100 + fraction).takeIf { it in 1..999999999999L }
}

internal fun SellState.validItemDetails(): Boolean =
    textFields.title.text.isNotBlank() && textFields.title.text.length <= 80 && textFields.description.text.isNotBlank() && textFields.description.text.length <= 500 &&
        selectedCategory != null && photos.size in 1..10 && photos.all { it.isValidUpload() } &&
        selectedCategory!!.attributes.all { it.isValidValue(textFields.attributes[it.key]?.text?.toString().orEmpty()) }

internal fun CategoryAttribute.isValidValue(value: String): Boolean {
    if (value.isBlank()) return !isRequired
    return when (type) {
        "select" -> value in options
        "integer" -> value.toLongOrNull()?.let { it in 0..2147483647L } == true
        "decimal" -> Regex("[0-9]+(\\.[0-9]+)?").matches(value) &&
            value.toDoubleOrNull()?.let { it.isFinite() && it in 0.0..999999999.0 } == true
        else -> value.length <= 255
    }
}

internal fun ListingMedia.isValidUpload(): Boolean = bytes.isNotEmpty() && bytes.size <= 5 * 1024 * 1024 &&
    contentType in setOf("image/jpeg", "image/png", "image/webp") &&
    fileName.isNotBlank() && fileName.none { it in "\"\r\n\\/" }

internal fun SellState.pricingOrNull(now: Instant): ListingPricing? {
    val amount = parsePriceMinor(textFields.price.text.toString()) ?: return null
    if (!auction) return ListingPricing.FixedPrice(amount)
    val incrementMinor = parsePriceMinor(textFields.increment.text.toString()) ?: return null
    if (start <= now.toEpochMilliseconds() || end <= start) return null
    return ListingPricing.Auction(
        startingPriceMinor = amount, minimumIncrementMinor = incrementMinor,
        startsAt = Instant.fromEpochMilliseconds(start), endsAt = Instant.fromEpochMilliseconds(end),
    )
}

internal fun SellState.deliveryOrNull(): ListingDelivery? {
    if (!shipping) return ListingDelivery.LocalPickup
    val weightKg = measurement(textFields.weight.text.toString(), 3, 99999.999) ?: return null
    val sides = textFields.dimensions.text.split(Regex("[×xX*]"))
    if (sides.size != 3) return null
    val values = sides.map { measurement(it, 2, 999999.99) ?: return null }
    return ListingDelivery.Shipping(weightKg = weightKg, lengthCm = values[0], widthCm = values[1], heightCm = values[2])
}

private fun measurement(value: String, precision: Int, maximum: Double): Double? {
    val normalized = value.trim().replace(',', '.')
    if (!Regex("[0-9]+(\\.[0-9]{1,$precision})?").matches(normalized)) return null
    return normalized.toDoubleOrNull()?.takeIf { it.isFinite() && it > 0 && it <= maximum }
}

internal fun SellState.toListing(now: Instant): CreateListing? {
    if (!validItemDetails()) return null
    return CreateListing(
        categoryId = categoryId ?: return null, title = textFields.title.text.toString().trim(), description = textFields.description.text.toString().trim(),
        condition = condition, pricing = pricingOrNull(now) ?: return null,
        images = photos, delivery = deliveryOrNull() ?: return null,
        attributes = selectedCategory!!.attributes.mapNotNull { definition ->
            textFields.attributes[definition.key]?.text?.toString()?.takeIf { it.isNotBlank() }?.let { definition.key to it }
        }.toMap(),
    )
}
