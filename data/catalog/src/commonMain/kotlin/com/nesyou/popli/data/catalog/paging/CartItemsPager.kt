package com.nesyou.popli.data.catalog.paging

import androidx.paging.Pager
import com.nesyou.popli.data.core.paging.pagePager
import com.nesyou.popli.domain.cart.models.CartItem
import com.nesyou.popli.domain.cart.repositories.CartRepository
import me.tatarka.inject.annotations.Inject

@Inject
class CartItemsPager(
    private val repository: CartRepository,
) {
    operator fun invoke(pageSize: Int = 20): Pager<Int, CartItem> =
        pagePager(pageSize = pageSize) { page, perPage ->
            repository.getCartItems(page = page, perPage = perPage)
        }
}
