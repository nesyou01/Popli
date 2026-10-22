package com.nesyou.popli.ui.reels.di

import com.nesyou.popli.data.core.scopes.ActivityScope
import com.nesyou.popli.ui.reels.ReelsPresenterFactory
import com.nesyou.popli.ui.reels.ReelsUiFactory
import com.slack.circuit.runtime.presenter.Presenter
import com.slack.circuit.runtime.ui.Ui
import me.tatarka.inject.annotations.IntoSet
import me.tatarka.inject.annotations.Provides

interface UiReelsComponent {
    @Provides
    @IntoSet
    @ActivityScope
    fun providesReelsUiFactory(impl: ReelsUiFactory): Ui.Factory = impl

    @Provides
    @IntoSet
    @ActivityScope
    fun providesReelsPresenterFactory(impl: ReelsPresenterFactory): Presenter.Factory = impl
}
