package com.nesyou.popli.data.catalog.requests

import com.nesyou.popli.domain.sell.models.CreateListing
import com.nesyou.popli.domain.sell.models.ListingDelivery
import com.nesyou.popli.domain.sell.models.ListingMedia
import com.nesyou.popli.domain.sell.models.ListingPricing
import io.ktor.client.request.forms.FormBuilder
import io.ktor.client.request.forms.MultiPartFormDataContent
import io.ktor.client.request.forms.formData
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders

internal fun CreateListing.toMultipart(): MultiPartFormDataContent {
    require(images.size in 1..10) { "A listing requires 1 to 10 images" }
    images.forEach { validateMedia(it, 5120 * 1024, setOf("image/jpeg", "image/png", "image/webp")) }
    video?.let { validateMedia(it, 102400 * 1024, setOf("video/mp4", "video/quicktime", "video/webm")) }

    return MultiPartFormDataContent(formData {
        append("category_id", categoryId.toString())
        append("title", title)
        append("description", description)
        append("condition", condition.value)
        append("currency", "MAD")
        when (val pricing = pricing) {
            is ListingPricing.Auction -> {
                append("selling_method", "auction")
                append("starting_price_minor", pricing.startingPriceMinor.toString())
                append("minimum_increment_minor", pricing.minimumIncrementMinor.toString())
                append("starts_at", pricing.startsAt.toString())
                append("ends_at", pricing.endsAt.toString())
            }
            is ListingPricing.FixedPrice -> {
                append("selling_method", "fixed_price")
                append("price_minor", pricing.priceMinor.toString())
            }
        }
        when (val delivery = delivery) {
            ListingDelivery.LocalPickup -> append("delivery_method", "local_pickup")
            is ListingDelivery.Shipping -> {
                append("delivery_method", "shipping")
                append("package_weight_kg", delivery.weightKg.toString())
                append("package_length_cm", delivery.lengthCm.toString())
                append("package_width_cm", delivery.widthCm.toString())
                append("package_height_cm", delivery.heightCm.toString())
                append("shipping_region", "MA")
            }
        }
        attributes.forEach { (key, value) -> append("attributes[$key]", value) }
        images.forEach { appendMedia("images[]", it) }
        video?.let { appendMedia("video", it) }
    })
}

private fun validateMedia(media: ListingMedia, maxBytes: Int, allowedTypes: Set<String>) {
    require(media.bytes.isNotEmpty() && media.bytes.size <= maxBytes) { "Invalid media size" }
    require(media.fileName.isNotBlank() && media.fileName.none { it == '"' || it == '\r' || it == '\n' || it == '\\' }) {
        "Invalid media filename"
    }
    require(media.contentType in allowedTypes) { "Unsupported media type" }
}

private fun FormBuilder.appendMedia(key: String, media: ListingMedia) {
    append(key, media.bytes, Headers.build {
        append(HttpHeaders.ContentType, ContentType.parse(media.contentType).toString())
        append(HttpHeaders.ContentDisposition, "filename=\"${media.fileName}\"")
    })
}
