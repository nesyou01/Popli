package com.nesyou.popli.ui.home.di

import com.nesyou.popli.data.core.scopes.ActivityScope
import com.nesyou.popli.ui.home.cart.CartPresenterFactory
import com.nesyou.popli.ui.home.cart.CartUiFactory
import com.nesyou.popli.ui.home.home.HomePresenterFactory
import com.nesyou.popli.ui.home.home.HomeUiFactory
import com.nesyou.popli.ui.home.main.MainPresenterFactory
import com.nesyou.popli.ui.home.main.MainUiFactory
import com.nesyou.popli.ui.home.sell.SellPresenterFactory
import com.nesyou.popli.ui.home.sell.SellUiFactory
import com.slack.circuit.runtime.presenter.Presenter
import com.slack.circuit.runtime.ui.Ui
import me.tatarka.inject.annotations.IntoSet
import me.tatarka.inject.annotations.Provides

interface UiHomeComponent {
    @Provides
    @IntoSet
    @ActivityScope
    fun providesCartUiFactory(impl: CartUiFactory): Ui.Factory = impl

    @Provides
    @IntoSet
    @ActivityScope
    fun providesCartPresenterFactory(impl: CartPresenterFactory): Presenter.Factory = impl

    @Provides
    @IntoSet
    @ActivityScope
    fun providesSellUiFactory(impl: SellUiFactory): Ui.Factory = impl

    @Provides
    @IntoSet
    @ActivityScope
    fun providesSellPresenterFactory(impl: SellPresenterFactory): Presenter.Factory = impl

    @Provides
    @IntoSet
    @ActivityScope
    fun providesMainUiFactory(impl: MainUiFactory): Ui.Factory = impl

    @Provides
    @IntoSet
    @ActivityScope
    fun providesMainPresenterFactory(impl: MainPresenterFactory): Presenter.Factory = impl

    @Provides
    @IntoSet
    @ActivityScope
    fun providesHomeUiFactory(impl: HomeUiFactory): Ui.Factory = impl

    @Provides
    @IntoSet
    @ActivityScope
    fun providesHomePresenterFactory(impl: HomePresenterFactory): Presenter.Factory = impl
}
