package com.nesyou.popli.ui.browse.di

import com.nesyou.popli.data.core.scopes.ActivityScope
import com.nesyou.popli.ui.browse.AuctionListingsPresenterFactory
import com.nesyou.popli.ui.browse.AuctionListingsUiFactory
import com.slack.circuit.runtime.presenter.Presenter
import com.slack.circuit.runtime.ui.Ui
import me.tatarka.inject.annotations.IntoSet
import me.tatarka.inject.annotations.Provides

//
// Created by Youness Lagmah on 10/24/26.
//

interface UiBrowseComponent {
    @Provides
    @IntoSet
    @ActivityScope
    fun provideProductDetailsUiFactory(impl: com.nesyou.popli.ui.browse.product.ProductDetailsUiFactory): Ui.Factory = impl

    @Provides
    @IntoSet
    @ActivityScope
    fun provideProductDetailsPresenterFactory(impl: com.nesyou.popli.ui.browse.product.ProductDetailsPresenterFactory): Presenter.Factory = impl

    @Provides
    @IntoSet
    @ActivityScope
    fun provideAuctionDetailsUiFactory(impl: com.nesyou.popli.ui.browse.details.AuctionDetailsUiFactory): Ui.Factory = impl

    @Provides
    @IntoSet
    @ActivityScope
    fun provideAuctionDetailsPresenterFactory(impl: com.nesyou.popli.ui.browse.details.AuctionDetailsPresenterFactory): Presenter.Factory = impl

    @Provides
    @IntoSet
    @ActivityScope
    fun provideAuctionListingsUiFactory(impl: AuctionListingsUiFactory): Ui.Factory = impl

    @Provides
    @IntoSet
    @ActivityScope
    fun provideAuctionListingsPresenterFactory(impl: AuctionListingsPresenterFactory): Presenter.Factory = impl
}

