package com.nesyou.popli.data.home.di

import com.nesyou.popli.data.core.scopes.Singleton
import com.nesyou.popli.data.home.repositories.HomeRepository
import com.nesyou.popli.data.home.repositories.impl.HomeRepositoryImpl
import me.tatarka.inject.annotations.Provides

interface DataHomeComponent {

    @Singleton
    @Provides
    fun provideHomeRepository(impl: HomeRepositoryImpl): HomeRepository = impl

}
