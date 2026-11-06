package com.nesyou.popli.data.catalog

import com.nesyou.popli.data.catalog.mappers.toDomain
import com.nesyou.popli.data.catalog.mappers.toEntity
import com.nesyou.popli.data.catalog.responses.ProductResultResponse
import com.nesyou.popli.data.core.responses.Api
import com.nesyou.popli.domain.catalog.models.ProductCondition
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ProductContractTest {
    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun mapsProductSummaryWithPriceInMinorUnitsAndWireCondition() {
        val product = decode(offer = """{
            "id": 20, "price_minor": 125000, "currency": "MAD", "is_active": true,
            "available_quantity": 2, "is_in_stock": true, "can_purchase": true,
            "variants": []
        }""").copy(imageUrl = "https://example.com/summary.jpg", condition = ProductCondition.LikeNew)
        val entity = product.toEntity(cachedAt = 1793923200000L)

        assertEquals(10L, entity.id)
        assertEquals(1L, entity.categoryId)
        assertEquals("Sneakers", entity.title)
        assertEquals("https://example.com/summary.jpg", entity.imageUrl)
        assertEquals("like_new", entity.condition)
        assertEquals(20L, entity.offerId)
        assertEquals(125000L, entity.priceMinor)
        assertEquals("MAD", entity.currency)
        assertEquals(1793923200000L, entity.cachedAt)
    }

    @Test
    fun mapsProductSummaryWithoutInventingAnOfferOrImage() {
        val entity = decode(offer = "null", nullableMetadata = true).toEntity(cachedAt = 1000L)

        assertNull(entity.imageUrl)
        assertNull(entity.offerId)
        assertNull(entity.priceMinor)
        assertNull(entity.currency)
    }

    @Test
    fun mapsOfferVariantsAndProductMetadata() {
        val product = decode(offer = """{
            "id": 20, "price_minor": 125000, "currency": "MAD", "is_active": true,
            "available_quantity": 2, "is_in_stock": true, "can_purchase": true,
            "variants": [{"id": 30, "name": "EU 42", "attributes": {"size": "42"},
                "available_quantity": 2, "is_available": true}]
        }""")
        assertEquals(10L, product.id)
        assertEquals(ProductCondition.New, product.condition)
        assertEquals("original_box", product.attributes["packaging"])
        assertEquals(125000L, product.offer?.priceMinor)
        assertTrue(requireNotNull(product.offer).canPurchase)
        val variant = requireNotNull(product.offer).variants.single()
        assertEquals("42", variant.attributes["size"])
        assertTrue(variant.isAvailable)
        assertEquals(2L, variant.availableQuantity)
        assertEquals("https://example.com/product.jpg", product.images.single().url)
        assertEquals(4.5, product.reviews.rating)
        assertEquals(2L, product.seller.reviewCount)
        assertEquals("Casablanca", product.shipping.shipsFromCity)
        assertTrue(product.authenticity.isVerified)
        assertNull(product.isFavorited)
        assertFalse(product.favoritesSupported)
    }

    @Test
    fun acceptsMissingOfferAndNullableMetadata() {
        val product = decode(offer = "null", nullableMetadata = true)
        assertNull(product.offer)
        assertNull(product.imageUrl)
        assertNull(product.seller.username)
        assertNull(product.seller.rating)
        assertNull(product.reviews.rating)
        assertNull(product.shipping.deliveryMinBusinessDays)
        assertNull(product.authenticity.verifiedAt)
        assertEquals(0, product.images.size)
        assertTrue(product.attributes.isEmpty())
    }

    private fun decode(offer: String, nullableMetadata: Boolean = false) =
        json.decodeFromString<Api<ProductResultResponse>>(
            """{
                "success": true, "message": "Product retrieved successfully.",
                "data": {"product": {
                    "id": 10, "category_id": 1, "title": "Sneakers", "description": "Description",
                    "condition": "new", "condition_label": "New with box",
                    "attributes": ${if (nullableMetadata) "{}" else """{"packaging": "original_box"}"""},
                    "image_url": null,
                    "images": ${if (nullableMetadata) "[]" else """[{"id": 1, "url": "https://example.com/product.jpg", "sort_order": 0}]"""},
                    "offer": $offer,
                    "seller": {"id": 2, "name": "Seller", "username": null, "avatar_url": null,
                        "is_verified": true, "rating": ${if (nullableMetadata) "null" else "4.5"},
                        "review_count": 2, "created_at": "2026-01-01T00:00:00Z"},
                    "reviews": {"scope": "seller", "count": 2, "rating": ${if (nullableMetadata) "null" else "4.5"}},
                    "questions_count": 3,
                    "shipping": {"ships_from_city": "Casablanca", "ships_from_country": "MA",
                        "delivery_min_business_days": null, "delivery_max_business_days": null},
                    "authenticity": {"is_verified": true, "verified_at": null},
                    "is_favorited": null, "favorites_supported": false
                }}
            }"""
        ).data!!.product.toDomain()
}
