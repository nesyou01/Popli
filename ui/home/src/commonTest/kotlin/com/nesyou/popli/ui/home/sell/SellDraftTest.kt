package com.nesyou.popli.ui.home.sell

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.mutableStateMapOf
import com.nesyou.popli.domain.home.models.CategoryAttribute
import com.nesyou.popli.domain.models.ImmutableList
import com.nesyou.popli.domain.sell.models.ListingDelivery
import com.nesyou.popli.domain.sell.models.ListingMedia
import com.nesyou.popli.domain.sell.models.ListingPricing
import com.nesyou.popli.domain.sell.models.SellingMethod
import com.nesyou.popli.ui.home.models.SellTextFields
import com.nesyou.popli.ui.home.utils.parsePriceMinor
import com.nesyou.popli.ui.home.utils.toListing
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.time.Instant

class SellDraftTest {
    private val now = Instant.fromEpochMilliseconds(1000)

    @Test fun moneyIsExactAndBounded() {
        assertEquals(12345L, parsePriceMinor("123.45"))
        assertEquals(10L, parsePriceMinor("0,10"))
        assertEquals(100L, parsePriceMinor("1"))
        assertEquals(999999999999L, parsePriceMinor("9999999999.99"))
        listOf("0", "-1", "NaN", "Infinity", "1.001", "1e2", "10000000000", "999999999999999999999999").forEach {
            assertNull(parsePriceMinor(it), it)
        }
    }

    @Test fun mapsBothPricingAndDeliveryVariants() {
        val auction = assertNotNull(validDraft().toListing(now))
        assertEquals("01ARZ3NDEKTSV4RRFFQ69G5FA9", auction.categoryId)
        assertEquals(12345L, assertIs<ListingPricing.Auction>(auction.pricing).startingPriceMinor)
        assertIs<ListingDelivery.Shipping>(auction.delivery)
        val fixed = assertNotNull(validDraft().copy(sellingMethod = SellingMethod.FixedPrice, shipping = false, start = 0, end = 0, textFields = validDraft().textFields.copy(increment = TextFieldState(""), dimensions = TextFieldState(""))).toListing(now))
        assertEquals(12345L, assertIs<ListingPricing.FixedPrice>(fixed.pricing).priceMinor)
        assertEquals(ListingDelivery.LocalPickup, fixed.delivery)
    }

    @Test fun rejectsIncompleteAndInvalidDrafts() {
        val draft = validDraft()
        listOf(draft.copy(textFields = draft.textFields.copy(title = TextFieldState(" "))), draft.copy(selectedCategory = null), draft.copy(photos = ImmutableList()),
            draft.copy(start = 1000), draft.copy(end = draft.start), draft.copy(textFields = draft.textFields.copy(weight = TextFieldState("Infinity"))),
            draft.copy(textFields = draft.textFields.copy(weight = TextFieldState("1.0001"))), draft.copy(textFields = draft.textFields.copy(dimensions = TextFieldState("1 x 2 x NaN"))),
            draft.copy(textFields = draft.textFields.copy(dimensions = TextFieldState("1 x 2 x 9999999"))), draft.copy(textFields = draft.textFields.copy(price = TextFieldState("1.001")))).forEach {
            assertNull(it.toListing(now))
        }
    }

    @Test fun validatesCategoryAttributesAndUsesApiKeys() {
        val category = testCategory(9).copy(
            attributes = listOf(CategoryAttribute("size", "Size", "select", listOf("40", "41"), true)),
        )
        val draft = validDraft().copy(selectedCategory = category)
        assertNull(draft.toListing(now))
        assertNull(draft.copy(textFields = draft.textFields.copy(attributes = mutableStateMapOf("size" to TextFieldState("99")))).toListing(now))
        assertEquals(mapOf("size" to "40"), assertNotNull(draft.copy(textFields = draft.textFields.copy(attributes = mutableStateMapOf("size" to TextFieldState("40")))).toListing(now)).attributes)
    }
}

internal fun validDraft() = SellState(
    sellingMethod = SellingMethod.Auction,
    condition = com.nesyou.popli.domain.catalog.models.ProductCondition.LikeNew,
    textFields = SellTextFields(
        title = TextFieldState("Shoes"),
        description = TextFieldState("Original box"),
        price = TextFieldState("123.45"),
        increment = TextFieldState("1"),
        weight = TextFieldState("1.2"),
        dimensions = TextFieldState("32 × 22 × 12"),
    ),
    selectedCategory = testCategory(9).copy(attributes = emptyList()),
    start = 2000,
    end = 3000,
    photos = ImmutableList(ListingMedia("photo.jpg", "image/jpeg", byteArrayOf(1))),
    eventSink = {},
)
