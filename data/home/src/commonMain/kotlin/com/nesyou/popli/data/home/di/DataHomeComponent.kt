package com.nesyou.popli.data.home.di

import com.nesyou.popli.data.core.scopes.Singleton
import com.nesyou.popli.data.home.repositories.HomeRepositoryImpl
import com.nesyou.popli.domain.home.repositories.HomeRepository
import me.tatarka.inject.annotations.Provides

interface DataHomeComponent {

    @Singleton
    @Provides
    fun provideHomeRepository(impl: HomeRepositoryImpl): HomeRepository = impl

}
