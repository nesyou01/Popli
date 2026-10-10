import com.nesyou.popli.gradle.conventions.addKspDependencyForAllTargets

plugins {
    id("com.nesyou.kmp")
    id("com.nesyou.kmp.library")
    id("com.nesyou.compose")

    alias(libs.plugins.ksp)
}

kotlin {
    android {
       namespace = "com.nesyou.popli.shared"
    }
    
    sourceSets {
        commonMain {
            dependencies {
                api(projects.data.core)

                api(projects.ui.core)
            }
        }
    }
}

addKspDependencyForAllTargets(libs.kotlininject.compiler)


ksp {
    arg("me.tatarka.inject.generateCompanionExtensions", "true")
}
