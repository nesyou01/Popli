plugins {
    id("com.nesyou.kmp")
    id("com.nesyou.kmp.library")
    id("com.nesyou.compose")
}

kotlin {
    android {
        namespace = "com.nesyou.popli.ui.common"
    }

    sourceSets {
        commonMain {
            dependencies {
                implementation(projects.ui.core)

                implementation(projects.data.core)
                implementation(projects.domain)

                implementation(libs.ktor.client.core)
            }
        }
    }
}
