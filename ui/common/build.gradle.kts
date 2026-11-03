plugins {
    id("com.nesyou.kmp")
    id("com.nesyou.kmp.library")
    id("com.nesyou.compose")
}

kotlin {
    android {
        namespace = "com.nesyou.popli.ui.common"
        withHostTest {}
    }

    sourceSets {
        commonTest.dependencies {
            implementation(kotlin("test"))
        }
        commonMain {
            dependencies {
                api(libs.paging.compose)
                implementation(libs.filekit.core)
                implementation(libs.filekit.dialogs.compose)

                implementation(projects.ui.core)

                implementation(projects.data.core)
                implementation(projects.domain)

                implementation(libs.ktor.client.core)
                implementation(libs.kotlinx.datetime)
            }
        }
    }
}
