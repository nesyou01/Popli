package com.nesyou.popli.di

import androidx.savedstate.serialization.SavedStateConfiguration
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.network.ktor3.KtorNetworkFetcherFactory
import coil3.request.crossfade
import coil3.svg.SvgDecoder
import com.nesyou.popli.data.core.scopes.ActivityScope
import com.nesyou.popli.ui.AppContent
import com.nesyou.popli.ui.SharedAppContent
import com.nesyou.popli.ui.activity.di.UiActivityComponent
import com.nesyou.popli.ui.auth.di.UiAuthComponent
import com.nesyou.popli.ui.browse.di.UiBrowseComponent
import com.nesyou.popli.ui.explore.di.UiExploreComponent
import com.nesyou.popli.ui.home.di.UiHomeComponent
import com.nesyou.popli.ui.navigation.AppScreen
import com.nesyou.popli.ui.profile.di.UiProfileComponent
import com.nesyou.popli.ui.reels.di.UiReelsComponent
import com.nesyou.popli.utils.PlatformMappers
import com.slack.circuit.foundation.Circuit
import com.slack.circuit.runtime.presenter.Presenter
import com.slack.circuit.runtime.screen.CircuitSaveable
import com.slack.circuit.runtime.ui.Ui
import com.slack.circuit.serialization.SerializableCircuitSaver
import com.slack.circuit.subcircuit.SubCircuit
import com.slack.circuit.subcircuit.SubPresenterFactory
import com.slack.circuit.subcircuit.SubUiFactory
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import me.tatarka.inject.annotations.Provides


//
// Created by Youness Lagmah on 9/7/26.
//

interface SharedUiComponent : UiAuthComponent,
    UiHomeComponent,
    UiExploreComponent,
    UiBrowseComponent,
    UiActivityComponent,
    UiReelsComponent,
    UiProfileComponent {

    @Provides
    @ActivityScope
    fun provideImageLoader(context: PlatformContext): ImageLoader =
        ImageLoader
            .Builder(context)
            .components {
                PlatformMappers.forEach(::add)
                add(SvgDecoder.Factory())
                add(KtorNetworkFetcherFactory())
            }
            .crossfade(true)
            .build()

    @Provides
    @ActivityScope
    fun provideSubCircuit(
        presenterFactories: Set<SubPresenterFactory>,
        uiFactories: Set<SubUiFactory>,
    ): SubCircuit = SubCircuit.builder()
        .addPresenterFactories(presenterFactories)
        .addUiFactories(uiFactories)
        .build()


    @OptIn(ExperimentalSerializationApi::class)
    @Provides
    @ActivityScope
    fun provideCircuitConfig(
        uiFactories: Set<Ui.Factory>,
        presenterFactories: Set<Presenter.Factory>,
    ): Circuit = Circuit.Builder()
        .addPresenterFactories(presenterFactories)
        .addUiFactories(uiFactories)
        .setCircuitSaver(
            SerializableCircuitSaver(
                SavedStateConfiguration {
                    serializersModule = SerializersModule {
                        polymorphic(CircuitSaveable::class) {
                            subclassesOfSealed(AppScreen.serializer())
                            subclass(
                                com.nesyou.popli.ui.navigation.ProfileUpdatedResult::class,
                                com.nesyou.popli.ui.navigation.ProfileUpdatedResult.serializer(),
                            )
                            subclass(
                                com.nesyou.popli.ui.navigation.ProfileFieldResult::class,
                                com.nesyou.popli.ui.navigation.ProfileFieldResult.serializer(),
                            )
                        }
                    }
                }
            )
        )
        .build()

    @Provides
    @ActivityScope
    fun provideSharedAppContent(impl: SharedAppContent): AppContent = impl

}
