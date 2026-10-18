plugins {
    id("com.nesyou.kmp")
    id("com.nesyou.kmp.library")
    id("com.nesyou.compose")
}

kotlin {
    android {
        namespace = "com.nesyou.popli.ui.auth"
    }

    sourceSets {
        commonMain {
            dependencies {
                implementation(libs.circuitx.subcircuit)

                implementation(projects.ui.common)
                implementation(projects.ui.core)
                api(projects.data.user)
            }
        }
    }
}
