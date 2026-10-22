plugins {
    id("com.nesyou.kmp")
    id("com.nesyou.kmp.library")
    id("com.nesyou.compose")
}

kotlin {
    android {
        namespace = "com.nesyou.popli.ui.core"

        androidResources {
            enable = true
        }
    }

    sourceSets {
        androidMain {
            dependencies {
                implementation(libs.androidx.core)
            }
        }

        commonMain {
            dependencies {
                api(libs.compose.ui)
                api(libs.compose.runtime)
                api(libs.compose.foundation)
                api(libs.compose.material3)
                api(libs.compose.components.resources)
                api(libs.compose.uiToolingPreview)
                api(libs.androidx.lifecycle.runtimeCompose)

                api(libs.circuit.foundation)
                api(libs.circuit.overlay)

                implementation(libs.ktor.client.core)

                implementation(libs.coil.compose)

                api(projects.ui.navigation)
                api(projects.ui.resources)

                implementation(libs.compose.components.resources)
            }
        }
    }
}
