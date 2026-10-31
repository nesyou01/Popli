package com.nesyou.popli.domain.product.models

data class ProductShipping(
    val shipsFromCity: String?,
    val shipsFromCountry: String?,
    val deliveryMinBusinessDays: Int?,
    val deliveryMaxBusinessDays: Int?,
)
