package com.nesyou.popli

import android.app.Application
import com.nesyou.popli.di.AndroidApplicationComponent

//
// Created by Youness Lagmah on 10/10/26.
//

class Popli : Application() {

    val component: AndroidApplicationComponent = AndroidApplicationComponent.create(this)
}