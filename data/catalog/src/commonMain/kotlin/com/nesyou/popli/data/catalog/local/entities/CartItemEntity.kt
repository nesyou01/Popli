package com.nesyou.popli.data.catalog.local.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey @ColumnInfo(name = "variant_id") val variantId: Long,
    @ColumnInfo(name = "offer_id") val offerId: Long,
    @ColumnInfo(name = "product_id") val productId: Long,
    val title: String,
    @ColumnInfo(name = "image_url") val imageUrl: String?,
    @ColumnInfo(name = "variant_name") val variantName: String,
    @ColumnInfo(name = "variant_attributes") val variantAttributes: String,
    val quantity: Int,
    @ColumnInfo(name = "unit_price_minor") val unitPriceMinor: Long,
    @ColumnInfo(name = "line_total_minor") val lineTotalMinor: Long,
    val currency: String,
    @ColumnInfo(name = "available_stock") val availableStock: Int,
    val availability: String,
)
