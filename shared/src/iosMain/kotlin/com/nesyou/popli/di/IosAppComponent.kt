package com.nesyou.popli.di

import com.nesyou.popli.data.core.scopes.Singleton
import me.tatarka.inject.annotations.Component

@Component
@Singleton
abstract class IosAppComponent : SharedAppComponent {

    companion object

}