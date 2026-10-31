package com.nesyou.popli.data.catalog.responses

import kotlinx.serialization.Serializable

@Serializable
internal data class ProductResultResponse(
    val product: ProductDetailsResponse,
)
