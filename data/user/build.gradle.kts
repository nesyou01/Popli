plugins {
    id("com.nesyou.kmp")
    id("com.nesyou.kmp.library")

    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    android {
        namespace = "com.nesyou.popli.data.user"
        withHostTest {}
    }

    sourceSets {
        commonTest.dependencies {
            implementation(kotlin("test"))
            implementation(libs.ktor.client.mock)
            implementation(libs.ktor.negotiation)
            implementation(libs.ktor.serialization)
        }

        commonMain {
            dependencies {
                implementation(projects.data.catalog)
                api(projects.data.core)
                api(projects.domain)
                api(libs.paging.common)

                implementation(libs.ktor.client.core)

                implementation(libs.datastore)

                implementation(libs.kotlinx.serialization)
            }
        }
    }
}


