package com.nesyou.popli.gradle.conventions

import com.nesyou.popli.gradle.conventions.utils.configureApp
import org.gradle.api.Plugin
import org.gradle.api.Project

class AndroidApplicationConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            with(pluginManager) {
                apply("com.android.application")
            }

            configureApp()
        }
    }
}