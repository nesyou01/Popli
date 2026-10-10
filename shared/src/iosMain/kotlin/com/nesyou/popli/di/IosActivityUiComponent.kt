package com.nesyou.popli.di

import com.nesyou.popli.data.core.scopes.ActivityScope
import me.tatarka.inject.annotations.Component


@ActivityScope
@Component
abstract class IosActivityUiComponent(
    @Component val applicationComponent: IosAppComponent
) : SharedUiComponent, IOSUiComponent {


    companion object

}