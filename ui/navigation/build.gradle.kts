plugins {
    id("com.nesyou.kmp")
    id("com.nesyou.kmp.library")

    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    android {
        namespace = "com.nesyou.popli.ui.navigation"
    }

    sourceSets {
        commonMain {
            dependencies {
                implementation(projects.domain)
                implementation(libs.circuit.runtime)
                implementation(libs.kotlinx.serialization)
            }
        }
    }
}
