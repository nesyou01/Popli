plugins {
    id("com.nesyou.kmp")
    id("com.nesyou.kmp.library")
    id("com.nesyou.compose")
}

kotlin {
    android {
        namespace = "com.nesyou.popli.ui.explore"
    }

    sourceSets {
        commonMain {
            dependencies {
                implementation(projects.data.core)
                implementation(projects.ui.core)
                implementation(projects.ui.common)
            }
        }
    }
}
