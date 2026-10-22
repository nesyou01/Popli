package com.nesyou.popli.data.reels.di

import com.nesyou.popli.data.core.scopes.Singleton
import com.nesyou.popli.data.reels.repositories.ReelsRepositoryImpl
import com.nesyou.popli.domain.reels.repositories.ReelsRepository
import me.tatarka.inject.annotations.Provides

interface DataReelsComponent {
    @Singleton
    @Provides
    fun provideReelsRepository(impl: ReelsRepositoryImpl): ReelsRepository = impl
}
