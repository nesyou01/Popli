plugins {
    id("com.nesyou.kmp")
    id("com.nesyou.kmp.library")
    id("com.nesyou.compose")
}

kotlin {
    android {
        namespace = "com.nesyou.popli.ui.home"
    }

    sourceSets {
        commonMain {
            dependencies {
                implementation(libs.kotlinx.collections)
                implementation(projects.data.core)
                implementation(projects.domain)
                implementation(projects.ui.core)
                implementation(projects.ui.common)
            }
        }
    }
}
