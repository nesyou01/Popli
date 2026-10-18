package com.nesyou.popli.ui.activity.di

import com.nesyou.popli.data.core.scopes.ActivityScope
import com.nesyou.popli.ui.activity.activity.ActivityPresenterFactory
import com.nesyou.popli.ui.activity.activity.ActivityUiFactory
import com.slack.circuit.runtime.presenter.Presenter
import com.slack.circuit.runtime.ui.Ui
import me.tatarka.inject.annotations.IntoSet
import me.tatarka.inject.annotations.Provides

interface UiActivityComponent {
    @Provides
    @IntoSet
    @ActivityScope
    fun providesActivityUiFactory(impl: ActivityUiFactory): Ui.Factory = impl

    @Provides
    @IntoSet
    @ActivityScope
    fun providesActivityPresenterFactory(impl: ActivityPresenterFactory): Presenter.Factory = impl
}
