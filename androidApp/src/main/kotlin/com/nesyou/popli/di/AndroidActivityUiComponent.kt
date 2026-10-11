package com.nesyou.popli.di

import android.app.Activity
import com.nesyou.popli.data.core.scopes.ActivityScope
import com.nesyou.popli.ui.AppContent
import me.tatarka.inject.annotations.Component
import me.tatarka.inject.annotations.Provides

@ActivityScope
@Component
abstract class AndroidActivityUiComponent(
    @Component val applicationComponent: AndroidApplicationComponent,
    @get:Provides val activity: Activity,
) : SharedUiComponent {

    abstract val appContent: AppContent


    companion object {

        fun create(activity: Activity) =
            AndroidActivityUiComponent.create(
                AndroidApplicationComponent.from(activity), activity
            )

    }
}