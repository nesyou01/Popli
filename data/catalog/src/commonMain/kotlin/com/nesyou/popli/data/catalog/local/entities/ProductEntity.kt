package com.nesyou.popli.data.catalog.local.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey val id: Long,
    @ColumnInfo(name = "category_id") val categoryId: Long,
    val title: String,
    @ColumnInfo(name = "image_url") val imageUrl: String?,
    val condition: String,
    @ColumnInfo(name = "offer_id") val offerId: Long?,
    @ColumnInfo(name = "price_minor") val priceMinor: Long?,
    val currency: String?,
    @ColumnInfo(name = "cached_at") val cachedAt: Long,
)
