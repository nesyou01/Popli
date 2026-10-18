plugins {
    id("com.nesyou.kmp")
    id("com.nesyou.kmp.library")

    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    android {
        namespace = "com.nesyou.popli.data.user"
    }

    sourceSets {
        commonMain {
            dependencies {
                api(projects.data.core)

                implementation(libs.ktor.client.core)

                implementation(libs.datastore)

                implementation(libs.kotlinx.serialization)
            }
        }
    }
}


