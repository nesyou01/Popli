package com.nesyou.popli.data.notifications.di

import com.nesyou.popli.data.core.scopes.Singleton
import com.nesyou.popli.data.notifications.repositories.NotificationsRepositoryImpl
import com.nesyou.popli.domain.notifications.repositories.NotificationsRepository
import me.tatarka.inject.annotations.Provides

interface DataNotificationsComponent {
    @Singleton
    @Provides
    fun provideNotificationsRepository(impl: NotificationsRepositoryImpl): NotificationsRepository = impl
}
