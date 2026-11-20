import com.nesyou.popli.gradle.conventions.addKspDependencyForAllTargets

plugins {
    id("com.nesyou.kmp")
    id("com.nesyou.kmp.library")
    id("com.nesyou.compose")

    alias(libs.plugins.ksp)
    alias(libs.plugins.room)
}

kotlin {
    android {
        namespace = "com.nesyou.popli.shared"
        withHostTest {}
    }
    
    sourceSets {
        iosTest.dependencies {
            implementation(kotlin("test"))
            implementation(libs.coroutines.test)
        }
        named("androidHostTest") {
            dependencies {
                implementation(kotlin("test"))
                implementation(libs.ktor.client.mock)
            }
        }
        androidMain {
            dependencies {
                implementation(libs.datastore.tink)
                implementation(libs.ktor.client.okhttp)
            }
        }

        commonMain {
            dependencies {
                api(libs.room.runtime)
                implementation(libs.sqlite.bundled)

                implementation(libs.circuitx.gestureNavigation)
                implementation(libs.circuit.serialization)
                api(libs.circuitx.subcircuit)

                api(projects.data.catalog)
                api(projects.data.core)
                api(projects.data.home)
                api(projects.data.notifications)
                api(projects.data.explore)
                api(projects.data.reels)
                api(projects.data.support)
                api(projects.data.user)

                api(projects.ui.core)
                api(projects.ui.auth)
                api(projects.ui.home)
                api(projects.ui.explore)
                api(projects.ui.browse)
                api(projects.ui.activity)
                api(projects.ui.reels)
                api(projects.ui.profile)

                api(libs.datastore)

                api(libs.kotlinx.serialization)

                api(libs.coil.compose)
                implementation(libs.coil.svg)
                implementation(libs.coil.network)

                api(libs.ktor.client.core)
                implementation(libs.ktor.client.auth)
                implementation(libs.bundles.ktor)
            }
        }

        iosMain {
            dependencies {
                implementation(libs.ktor.client.darwin)
            }
        }
    }
}

addKspDependencyForAllTargets(libs.kotlininject.compiler)
addKspDependencyForAllTargets(libs.room.compiler)


ksp {
    arg("me.tatarka.inject.generateCompanionExtensions", "true")
}

room {
    schemaDirectory("$projectDir/schemas")
}
