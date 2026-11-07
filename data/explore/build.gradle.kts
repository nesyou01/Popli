plugins {
    id("com.nesyou.kmp")
    id("com.nesyou.kmp.library")

    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    android {
        namespace = "com.nesyou.popli.data.explore"
    }

    sourceSets {
        commonMain {
            dependencies {
                implementation(projects.data.catalog)
                api(projects.data.core)
                api(projects.domain)

                implementation(projects.data.home)

                implementation(libs.ktor.client.core)

                implementation(libs.kotlinx.serialization)
            }
        }
    }
}
