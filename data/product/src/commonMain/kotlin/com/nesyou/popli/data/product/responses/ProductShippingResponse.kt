package com.nesyou.popli.data.product.responses

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class ProductShippingResponse(
    @SerialName("ships_from_city")
    val shipsFromCity: String?,
    @SerialName("ships_from_country")
    val shipsFromCountry: String?,
    @SerialName("delivery_min_business_days")
    val deliveryMinBusinessDays: Int?,
    @SerialName("delivery_max_business_days")
    val deliveryMaxBusinessDays: Int?,
)
