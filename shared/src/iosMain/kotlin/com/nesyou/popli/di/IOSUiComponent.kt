package com.nesyou.popli.di

import com.nesyou.popli.IOSContent
import com.nesyou.popli.MainViewController
import com.nesyou.popli.data.core.scopes.ActivityScope
import me.tatarka.inject.annotations.Provides

interface IOSUiComponent {

    @Provides
    @ActivityScope
    fun provideIOSContent(impl: MainViewController): IOSContent = impl
}
