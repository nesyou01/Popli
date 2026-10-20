plugins {
    id("com.nesyou.kmp")
    id("com.nesyou.kmp.library")

    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    android {
        namespace = "com.nesyou.popli.data.home"
        withHostTest {}
    }

    sourceSets {
        commonMain {
            dependencies {
                api(projects.data.core)
                api(projects.domain)

                implementation(projects.data.user)

                implementation(libs.ktor.client.core)

                implementation(libs.datastore)

                implementation(libs.kotlinx.serialization)
            }
        }
    }
}
