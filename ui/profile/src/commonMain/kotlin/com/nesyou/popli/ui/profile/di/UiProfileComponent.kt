package com.nesyou.popli.ui.profile.di

import com.nesyou.popli.data.core.scopes.ActivityScope
import com.nesyou.popli.ui.profile.me.ProfilePresenterFactory
import com.nesyou.popli.ui.profile.me.ProfileUiFactory
import com.slack.circuit.runtime.presenter.Presenter
import com.slack.circuit.runtime.ui.Ui
import me.tatarka.inject.annotations.IntoSet
import me.tatarka.inject.annotations.Provides

interface UiProfileComponent {
    @Provides
    @IntoSet
    @ActivityScope
    fun providesShopUiFactory(impl: com.nesyou.popli.ui.profile.shop.ShopUiFactory): Ui.Factory = impl

    @Provides
    @IntoSet
    @ActivityScope
    fun providesShopPresenterFactory(impl: com.nesyou.popli.ui.profile.shop.ShopPresenterFactory): Presenter.Factory = impl

    @Provides
    @IntoSet
    @ActivityScope
    fun providesUpdateProfileFieldUiFactory(impl: com.nesyou.popli.ui.profile.edit.field.UpdateProfileFieldUiFactory): Ui.Factory = impl

    @Provides
    @IntoSet
    @ActivityScope
    fun providesUpdateProfileFieldPresenterFactory(impl: com.nesyou.popli.ui.profile.edit.field.UpdateProfileFieldPresenterFactory): Presenter.Factory = impl

    @Provides
    @IntoSet
    @ActivityScope
    fun providesEditProfileUiFactory(impl: com.nesyou.popli.ui.profile.edit.EditProfileUiFactory): Ui.Factory = impl

    @Provides
    @IntoSet
    @ActivityScope
    fun providesEditProfilePresenterFactory(impl: com.nesyou.popli.ui.profile.edit.EditProfilePresenterFactory): Presenter.Factory = impl

    @Provides
    @IntoSet
    @ActivityScope
    fun providesTermsPoliciesUiFactory(impl: com.nesyou.popli.ui.profile.policies.TermsPoliciesUiFactory): Ui.Factory = impl

    @Provides
    @IntoSet
    @ActivityScope
    fun providesTermsPoliciesPresenterFactory(impl: com.nesyou.popli.ui.profile.policies.TermsPoliciesPresenterFactory): Presenter.Factory = impl

    @Provides
    @IntoSet
    @ActivityScope
    fun providesPolicyUiFactory(impl: com.nesyou.popli.ui.profile.policies.PolicyUiFactory): Ui.Factory = impl

    @Provides
    @IntoSet
    @ActivityScope
    fun providesPolicyPresenterFactory(impl: com.nesyou.popli.ui.profile.policies.PolicyPresenterFactory): Presenter.Factory = impl


    @Provides
    @IntoSet
    @ActivityScope
    fun providesSupportTopicUiFactory(impl: com.nesyou.popli.ui.profile.support.topic.SupportTopicUiFactory): Ui.Factory = impl

    @Provides
    @IntoSet
    @ActivityScope
    fun providesSupportTopicPresenterFactory(impl: com.nesyou.popli.ui.profile.support.topic.SupportTopicPresenterFactory): Presenter.Factory = impl

    @Provides
    @IntoSet
    @ActivityScope
    fun providesHelpSupportUiFactory(impl: com.nesyou.popli.ui.profile.support.HelpSupportUiFactory): Ui.Factory = impl

    @Provides
    @IntoSet
    @ActivityScope
    fun providesHelpSupportPresenterFactory(impl: com.nesyou.popli.ui.profile.support.HelpSupportPresenterFactory): Presenter.Factory = impl

    @Provides
    @IntoSet
    @ActivityScope
    fun providesMyReviewsUiFactory(impl: com.nesyou.popli.ui.profile.reviews.MyReviewsUiFactory): Ui.Factory = impl

    @Provides
    @IntoSet
    @ActivityScope
    fun providesMyReviewsPresenterFactory(impl: com.nesyou.popli.ui.profile.reviews.MyReviewsPresenterFactory): Presenter.Factory = impl

    @Provides
    @IntoSet
    @ActivityScope
    fun providesAddAddressUiFactory(impl: com.nesyou.popli.ui.profile.addresses.add.AddAddressUiFactory): Ui.Factory = impl

    @Provides
    @IntoSet
    @ActivityScope
    fun providesAddAddressPresenterFactory(impl: com.nesyou.popli.ui.profile.addresses.add.AddAddressPresenterFactory): Presenter.Factory = impl

    @Provides
    @IntoSet
    @ActivityScope
    fun providesAddressesUiFactory(impl: com.nesyou.popli.ui.profile.addresses.AddressesUiFactory): Ui.Factory = impl

    @Provides
    @IntoSet
    @ActivityScope
    fun providesAddressesPresenterFactory(impl: com.nesyou.popli.ui.profile.addresses.AddressesPresenterFactory): Presenter.Factory = impl

    @Provides
    @IntoSet
    @ActivityScope
    fun providesMyOrdersUiFactory(impl: com.nesyou.popli.ui.profile.orders.MyOrdersUiFactory): Ui.Factory = impl

    @Provides
    @IntoSet
    @ActivityScope
    fun providesMyOrdersPresenterFactory(impl: com.nesyou.popli.ui.profile.orders.MyOrdersPresenterFactory): Presenter.Factory = impl

    @Provides
    @IntoSet
    @ActivityScope
    fun providesMyBidsUiFactory(impl: com.nesyou.popli.ui.profile.bids.MyBidsUiFactory): Ui.Factory = impl

    @Provides
    @IntoSet
    @ActivityScope
    fun providesMyBidsPresenterFactory(impl: com.nesyou.popli.ui.profile.bids.MyBidsPresenterFactory): Presenter.Factory = impl

    @Provides
    @IntoSet
    @ActivityScope
    fun providesSavedItemsUiFactory(impl: com.nesyou.popli.ui.profile.saved.SavedItemsUiFactory): Ui.Factory = impl

    @Provides
    @IntoSet
    @ActivityScope
    fun providesSavedItemsPresenterFactory(impl: com.nesyou.popli.ui.profile.saved.SavedItemsPresenterFactory): Presenter.Factory = impl

    @Provides
    @IntoSet
    @ActivityScope
    fun providesProfileUiFactory(impl: ProfileUiFactory): Ui.Factory = impl

    @Provides
    @IntoSet
    @ActivityScope
    fun providesProfilePresenterFactory(impl: ProfilePresenterFactory): Presenter.Factory = impl
}
