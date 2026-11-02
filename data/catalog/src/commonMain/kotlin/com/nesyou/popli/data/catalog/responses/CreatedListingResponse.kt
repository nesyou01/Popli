package com.nesyou.popli.data.catalog.responses

import com.nesyou.popli.domain.sell.models.CreatedListing
import com.nesyou.popli.domain.sell.models.SellingMethod
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class CreateListingResultResponse(val listing: CreatedListingResponse)

@Serializable
internal data class CreatedListingResponse(
    val id: Long,
    @SerialName("product_id") val productId: Long,
    @SerialName("selling_method") val sellingMethod: String,
    val status: String,
) {
    fun toDomain(): CreatedListing = CreatedListing(
        id = id,
        productId = productId,
        sellingMethod = when (sellingMethod) {
            "auction" -> SellingMethod.Auction
            "fixed_price" -> SellingMethod.FixedPrice
            else -> error("Unknown selling method: $sellingMethod")
        },
        status = status,
    )
}
