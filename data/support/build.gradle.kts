plugins {
    id("com.nesyou.kmp")
    id("com.nesyou.kmp.library")
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    android {
        namespace = "com.nesyou.popli.data.support"
        withHostTest {}
    }

    sourceSets {
        commonMain.dependencies {
            api(projects.data.core)
            api(projects.domain)
            implementation(libs.ktor.client.core)
            implementation(libs.kotlinx.serialization)
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
            implementation(libs.ktor.client.mock)
            implementation(libs.ktor.negotiation)
            implementation(libs.ktor.serialization)
        }
    }
}
