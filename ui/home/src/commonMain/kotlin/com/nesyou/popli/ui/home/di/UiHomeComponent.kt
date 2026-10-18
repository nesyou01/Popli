package com.nesyou.popli.ui.home.di

import com.nesyou.popli.data.core.scopes.ActivityScope
import com.nesyou.popli.ui.home.main.MainPresenterFactory
import com.nesyou.popli.ui.home.main.MainUiFactory
import com.slack.circuit.runtime.presenter.Presenter
import com.slack.circuit.runtime.ui.Ui
import me.tatarka.inject.annotations.IntoSet
import me.tatarka.inject.annotations.Provides

interface UiHomeComponent {
    @Provides
    @IntoSet
    @ActivityScope
    fun providesMainUiFactory(impl: MainUiFactory): Ui.Factory = impl

    @Provides
    @IntoSet
    @ActivityScope
    fun providesMainPresenterFactory(impl: MainPresenterFactory): Presenter.Factory = impl
}
