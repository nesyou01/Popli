package com.nesyou.popli.ui.explore.di

import com.nesyou.popli.data.core.scopes.ActivityScope
import com.nesyou.popli.ui.explore.explore.ExplorePresenterFactory
import com.nesyou.popli.ui.explore.explore.ExploreUiFactory
import com.slack.circuit.runtime.presenter.Presenter
import com.slack.circuit.runtime.ui.Ui
import me.tatarka.inject.annotations.IntoSet
import me.tatarka.inject.annotations.Provides

interface UiExploreComponent {
    @Provides
    @IntoSet
    @ActivityScope
    fun providesExploreUiFactory(impl: ExploreUiFactory): Ui.Factory = impl

    @Provides
    @IntoSet
    @ActivityScope
    fun providesExplorePresenterFactory(impl: ExplorePresenterFactory): Presenter.Factory = impl
}
