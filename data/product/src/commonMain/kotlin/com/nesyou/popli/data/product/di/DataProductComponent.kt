package com.nesyou.popli.data.product.di

import com.nesyou.popli.data.core.scopes.Singleton
import com.nesyou.popli.data.product.repositories.ProductRepositoryImpl
import com.nesyou.popli.domain.product.repositories.ProductRepository
import me.tatarka.inject.annotations.Provides

interface DataProductComponent {
    @Singleton
    @Provides
    fun provideProductRepository(impl: ProductRepositoryImpl): ProductRepository = impl
}
