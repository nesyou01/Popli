package com.nesyou.popli.domain.product.repositories

import com.nesyou.popli.domain.product.models.ProductDetails

interface ProductRepository {
    suspend fun getProduct(productId: Long): ProductDetails
}
