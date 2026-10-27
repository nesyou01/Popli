package com.nesyou.popli.ui.activity.di

import com.nesyou.popli.data.core.scopes.ActivityScope
import com.nesyou.popli.ui.activity.notifications.NotificationsPresenterFactory
import com.nesyou.popli.ui.activity.notifications.NotificationsUiFactory
import com.slack.circuit.runtime.presenter.Presenter
import com.slack.circuit.runtime.ui.Ui
import me.tatarka.inject.annotations.IntoSet
import me.tatarka.inject.annotations.Provides

interface UiActivityComponent {
    @Provides
    @IntoSet
    @ActivityScope
    fun providesNotificationsUiFactory(impl: NotificationsUiFactory): Ui.Factory = impl

    @Provides
    @IntoSet
    @ActivityScope
    fun providesNotificationsPresenterFactory(impl: NotificationsPresenterFactory): Presenter.Factory = impl
}
