plugins {
    id("com.nesyou.kmp")
    id("com.nesyou.kmp.library")
    id("com.nesyou.compose")
}

kotlin {
    android {
        namespace = "com.nesyou.popli.ui.home"
        withHostTest {
            isReturnDefaultValues = true
        }
    }

    sourceSets {
        commonTest.dependencies {
            implementation(kotlin("test"))
            implementation(libs.coroutines.test)
            implementation(libs.circuit.test)
        }
        commonMain {
            dependencies {
                implementation(libs.kotlinx.datetime)
                implementation(libs.androidx.navigationevent.compose)
                implementation(projects.data.core)
                implementation(projects.data.home)
                implementation(projects.data.catalog)
                implementation(projects.domain)
                implementation(projects.ui.core)
                implementation(projects.ui.common)
            }
        }
    }
}
