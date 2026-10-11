package com.nesyou.popli.di

import com.nesyou.popli.data.core.scopes.ActivityScope
import com.nesyou.popli.ui.AppContent
import com.nesyou.popli.ui.SharedAppContent
import me.tatarka.inject.annotations.Provides


//
// Created by Youness Lagmah on 9/7/26.
//

interface SharedUiComponent {


    @Provides
    @ActivityScope
    fun provideSharedAppContent(impl: SharedAppContent): AppContent = impl

}
