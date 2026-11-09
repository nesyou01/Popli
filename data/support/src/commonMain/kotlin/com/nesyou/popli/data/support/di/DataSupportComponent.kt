package com.nesyou.popli.data.support.di

import com.nesyou.popli.data.core.scopes.Singleton
import com.nesyou.popli.data.support.repositories.PoliciesRepositoryImpl
import com.nesyou.popli.data.support.repositories.SupportRepositoryImpl
import com.nesyou.popli.domain.policies.repositories.PoliciesRepository
import com.nesyou.popli.domain.support.repositories.SupportRepository
import me.tatarka.inject.annotations.Provides

interface DataSupportComponent {
    @Singleton
    @Provides
    fun providePoliciesRepository(impl: PoliciesRepositoryImpl): PoliciesRepository = impl

    @Singleton
    @Provides
    fun provideSupportRepository(impl: SupportRepositoryImpl): SupportRepository = impl
}
