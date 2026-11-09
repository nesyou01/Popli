package com.nesyou.popli.data.support.di

import com.nesyou.popli.data.core.scopes.Singleton
import com.nesyou.popli.data.support.repositories.SupportRepositoryImpl
import com.nesyou.popli.domain.support.repositories.SupportRepository
import me.tatarka.inject.annotations.Provides

interface DataSupportComponent {
    @Singleton
    @Provides
    fun provideSupportRepository(impl: SupportRepositoryImpl): SupportRepository = impl
}
