package com.nesyou.popli.di

import coil3.PlatformContext
import com.nesyou.popli.IOSContent
import com.nesyou.popli.data.core.scopes.ActivityScope
import me.tatarka.inject.annotations.Component
import me.tatarka.inject.annotations.Provides


@ActivityScope
@Component
abstract class IosActivityUiComponent(
    @Component val applicationComponent: IosAppComponent
) : SharedUiComponent, IOSUiComponent {

    abstract val iosContent: IOSContent

    @Provides
    @ActivityScope
    fun providePlatformContext(): PlatformContext = PlatformContext.INSTANCE

    companion object

}
