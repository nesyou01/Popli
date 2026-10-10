package com.nesyou.popli.di

import android.app.Application
import android.content.Context
import com.nesyou.popli.Popli
import com.nesyou.popli.data.core.scopes.Singleton
import me.tatarka.inject.annotations.Component
import me.tatarka.inject.annotations.Provides

@Singleton
@Component
abstract class AndroidApplicationComponent(
    @get:Provides val application: Application,
) : SharedAppComponent {


    @Provides
    @Singleton
    fun provideContext(app: Application): Context = app.applicationContext


    companion object {
        fun from(context: Context): AndroidApplicationComponent {
            return (context.applicationContext as Popli).component
        }
    }

}