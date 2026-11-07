package com.nesyou.popli.data.catalog.di

import com.nesyou.popli.data.catalog.repositories.AuctionRepositoryImpl
import com.nesyou.popli.data.catalog.repositories.CartRepositoryImpl
import com.nesyou.popli.data.catalog.repositories.DiscussionsRepositoryImpl
import com.nesyou.popli.data.catalog.repositories.FavoritesRepositoryImpl
import com.nesyou.popli.data.catalog.repositories.OrdersRepositoryImpl
import com.nesyou.popli.data.catalog.repositories.ProductRepositoryImpl
import com.nesyou.popli.data.catalog.repositories.SellRepositoryImpl
import com.nesyou.popli.data.core.scopes.Singleton
import com.nesyou.popli.domain.auction.repositories.AuctionRepository
import com.nesyou.popli.domain.cart.repositories.CartRepository
import com.nesyou.popli.domain.discussions.repositories.DiscussionsRepository
import com.nesyou.popli.domain.favorites.repositories.FavoritesRepository
import com.nesyou.popli.domain.orders.repositories.OrdersRepository
import com.nesyou.popli.domain.product.repositories.ProductRepository
import com.nesyou.popli.domain.sell.repositories.SellRepository
import me.tatarka.inject.annotations.Provides

interface DataCatalogComponent {
    @Singleton
    @Provides
    fun provideOrdersRepository(impl: OrdersRepositoryImpl): OrdersRepository = impl

    @Singleton
    @Provides
    fun provideCartRepository(impl: CartRepositoryImpl): CartRepository = impl

    @Singleton
    @Provides
    fun provideFavoritesRepository(impl: FavoritesRepositoryImpl): FavoritesRepository = impl

    @Singleton
    @Provides
    fun provideSellRepository(impl: SellRepositoryImpl): SellRepository = impl

    @Singleton
    @Provides
    fun provideAuctionRepository(impl: AuctionRepositoryImpl): AuctionRepository = impl

    @Singleton
    @Provides
    fun provideProductRepository(impl: ProductRepositoryImpl): ProductRepository = impl

    @Singleton
    @Provides
    fun provideDiscussionsRepository(impl: DiscussionsRepositoryImpl): DiscussionsRepository = impl
}
