package com.nesyou.popli.ui.profile.di

import com.nesyou.popli.data.core.scopes.ActivityScope
import com.nesyou.popli.ui.profile.profile.ProfilePresenterFactory
import com.nesyou.popli.ui.profile.profile.ProfileUiFactory
import com.slack.circuit.runtime.presenter.Presenter
import com.slack.circuit.runtime.ui.Ui
import me.tatarka.inject.annotations.IntoSet
import me.tatarka.inject.annotations.Provides

interface UiProfileComponent {
    @Provides
    @IntoSet
    @ActivityScope
    fun providesProfileUiFactory(impl: ProfileUiFactory): Ui.Factory = impl

    @Provides
    @IntoSet
    @ActivityScope
    fun providesProfilePresenterFactory(impl: ProfilePresenterFactory): Presenter.Factory = impl
}
