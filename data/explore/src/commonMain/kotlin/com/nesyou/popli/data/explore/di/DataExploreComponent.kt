package com.nesyou.popli.data.explore.di

import com.nesyou.popli.data.core.scopes.Singleton
import com.nesyou.popli.data.explore.repositories.ExploreRepositoryImpl
import com.nesyou.popli.domain.explore.repositories.ExploreRepository
import me.tatarka.inject.annotations.Provides

interface DataExploreComponent {

    @Singleton
    @Provides
    fun provideExploreRepository(impl: ExploreRepositoryImpl): ExploreRepository = impl
}
