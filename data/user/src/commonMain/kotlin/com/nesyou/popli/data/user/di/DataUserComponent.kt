package com.nesyou.popli.data.user.di

import com.nesyou.popli.data.core.scopes.Singleton
import com.nesyou.popli.data.core.utils.DataStoreFactory
import com.nesyou.popli.data.user.local.UserSessionDataSource
import com.nesyou.popli.data.user.local.UserSettingsSerializer
import com.nesyou.popli.data.user.repositories.impl.AuthRepositoryImpl
import com.nesyou.popli.data.user.repositories.impl.EditProfileRepositoryImpl
import com.nesyou.popli.data.user.repositories.impl.ProfileRepositoryImpl
import com.nesyou.popli.data.user.session.AuthSessionManager
import com.nesyou.popli.domain.user.repositories.AuthRepository
import com.nesyou.popli.domain.user.repositories.EditProfileRepository
import com.nesyou.popli.domain.user.repositories.ProfileRepository
import me.tatarka.inject.annotations.Provides

//
// Created by Youness Lagmah on 9/11/26.
//

interface DataUserComponent {

    @Singleton
    @Provides
    fun provideProfileRepository(
        impl: ProfileRepositoryImpl,
    ): ProfileRepository = impl

    @Singleton
    @Provides
    fun provideEditProfileRepository(impl: EditProfileRepositoryImpl): EditProfileRepository = impl

    @Singleton
    @Provides
    fun provideAuthRepository(impl: AuthRepositoryImpl): AuthRepository = impl

    @Singleton
    @Provides
    fun provideAuthSessionManager(sessionDataSource: UserSessionDataSource): AuthSessionManager =
        AuthSessionManager(sessionDataSource)

    @Singleton
    @Provides
    fun provideUserSessionDataStore(
        dataStoreFactory: DataStoreFactory,
        serializer: UserSettingsSerializer
    ): UserSessionDataSource =
        dataStoreFactory.createSecure(
            serializer = serializer,
            fileName = "session",
        )
}

