package com.nesyou.popli.data.product.responses

import kotlinx.serialization.Serializable

@Serializable
internal data class ProductResultResponse(
    val product: ProductDetailsResponse,
)
