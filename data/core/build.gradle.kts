plugins {
    id("com.nesyou.kmp")
    id("com.nesyou.kmp.library")

    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    android {
        namespace = "com.nesyou.popli.data.core"
    }

    sourceSets {
        commonMain {
            dependencies {
                api(projects.domain)
                implementation(libs.paging.common)

                api(libs.kotlininject.runtime)

                api(libs.coroutines.core)
                api(libs.kotlinx.serialization)

                implementation(libs.ktor.client.core)

                implementation(libs.datastore)
            }
        }
    }
}
