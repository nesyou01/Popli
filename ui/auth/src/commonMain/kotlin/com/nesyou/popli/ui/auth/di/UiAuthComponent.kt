package com.nesyou.popli.ui.auth.di

import com.nesyou.popli.data.core.scopes.ActivityScope
import com.nesyou.popli.ui.auth.login.LoginPresenterFactory
import com.nesyou.popli.ui.auth.login.LoginUiFactory
import com.nesyou.popli.ui.auth.oauth.OAuthPresenterFactory
import com.nesyou.popli.ui.auth.oauth.OAuthUiFactory
import com.nesyou.popli.ui.auth.otp.OTPPresenterFactory
import com.nesyou.popli.ui.auth.otp.OTPUiFactory
import com.nesyou.popli.ui.auth.register.RegisterPresenterFactory
import com.nesyou.popli.ui.auth.register.RegisterUiFactory
import com.nesyou.popli.ui.auth.welcome.WelcomePresenterFactory
import com.nesyou.popli.ui.auth.welcome.WelcomeUiFactory
import com.slack.circuit.runtime.presenter.Presenter
import com.slack.circuit.runtime.ui.Ui
import com.slack.circuit.subcircuit.SubPresenterFactory
import com.slack.circuit.subcircuit.SubUiFactory
import me.tatarka.inject.annotations.IntoSet
import me.tatarka.inject.annotations.Provides

//
// Created by Youness Lagmah on 9/9/26.
//

interface UiAuthComponent {

    @Provides
    @IntoSet
    @ActivityScope
    fun providesOAuthPresenterFactory(impl: OAuthPresenterFactory): SubPresenterFactory = impl

    @Provides
    @IntoSet
    @ActivityScope
    fun providesOAuthUiFactory(impl: OAuthUiFactory): SubUiFactory = impl



    @Provides
    @IntoSet
    @ActivityScope
    fun providesWelcomeUiFactory(impl: WelcomeUiFactory): Ui.Factory = impl


    @Provides
    @IntoSet
    @ActivityScope
    fun providesWelcomePresenterFactory(impl: WelcomePresenterFactory): Presenter.Factory = impl


    @Provides
    @IntoSet
    @ActivityScope
    fun providesLoginUiFactory(impl: LoginUiFactory): Ui.Factory = impl


    @Provides
    @IntoSet
    @ActivityScope
    fun providesLoginPresenterFactory(impl: LoginPresenterFactory): Presenter.Factory = impl



    @Provides
    @IntoSet
    @ActivityScope
    fun providesOTPUiFactory(impl: OTPUiFactory): Ui.Factory = impl


    @Provides
    @IntoSet
    @ActivityScope
    fun providesOTPPresenterFactory(impl: OTPPresenterFactory): Presenter.Factory = impl


    @Provides
    @IntoSet
    @ActivityScope
    fun providesRegisterUiFactory(impl: RegisterUiFactory): Ui.Factory = impl


    @Provides
    @IntoSet
    @ActivityScope
    fun providesRegisterPresenterFactory(impl: RegisterPresenterFactory): Presenter.Factory = impl

}
