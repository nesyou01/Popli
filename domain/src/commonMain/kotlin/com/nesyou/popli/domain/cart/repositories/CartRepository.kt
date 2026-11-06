package com.nesyou.popli.domain.cart.repositories

import com.nesyou.popli.domain.cart.models.CartItem
import com.nesyou.popli.domain.models.Page

interface CartRepository {
    suspend fun getCartItems(page: Int = 1, perPage: Int = 20): Page<CartItem>

    suspend fun upsertItem(item: CartItem)

    suspend fun setQuantity(variantId: Long, quantity: Int)

    suspend fun removeItem(variantId: Long)

    suspend fun clearCart()

    suspend fun syncCart()
}
