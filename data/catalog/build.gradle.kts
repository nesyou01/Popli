plugins {
    id("com.nesyou.kmp")
    id("com.nesyou.kmp.library")

    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    android {
        namespace = "com.nesyou.popli.data.catalog"
        withHostTest {}
    }

    sourceSets {
        commonTest.dependencies {
            implementation(libs.paging.testing)
            implementation(kotlin("test"))
            implementation(libs.ktor.client.mock)
            implementation(libs.ktor.negotiation)
            implementation(libs.ktor.serialization)
        }
        commonMain {
            dependencies {
                api(libs.room.runtime)
                api(projects.data.core)
                api(projects.domain)

                api(libs.paging.common)

                implementation(projects.data.user)

                implementation(libs.ktor.client.core)

                implementation(libs.kotlinx.serialization)
            }
        }
    }
}
