package com.nesyou.popli.di

import com.nesyou.popli.data.catalog.local.daos.CartDao
import com.nesyou.popli.data.catalog.local.daos.ProductDao
import com.nesyou.popli.data.core.scopes.Singleton
import com.nesyou.popli.database.PopliDatabase
import me.tatarka.inject.annotations.Provides

//
// Created by Youness Lagmah on 11/6/26.
//

interface DaoComponent {

    @Singleton
    @Provides
    fun provideCartDao(database: PopliDatabase): CartDao = database.cartDao()

    @Singleton
    @Provides
    fun provideProductDao(database: PopliDatabase): ProductDao = database.productDao()



}
