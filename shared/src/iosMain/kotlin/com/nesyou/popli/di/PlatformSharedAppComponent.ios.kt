package com.nesyou.popli.di

import com.nesyou.popli.data.core.scopes.Singleton
import com.nesyou.popli.data.core.utils.DataStoreFactory
import com.nesyou.popli.utils.IOSDataStoreFactory
import me.tatarka.inject.annotations.Provides

actual interface PlatformSharedAppComponent {

    @Singleton
    @Provides
    fun provideDataStoreFactory(impl: IOSDataStoreFactory): DataStoreFactory = impl

}
