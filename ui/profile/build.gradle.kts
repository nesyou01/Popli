plugins {
    id("com.nesyou.kmp")
    id("com.nesyou.kmp.library")
    id("com.nesyou.compose")
}

kotlin {
    android {
        namespace = "com.nesyou.popli.ui.profile"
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
                implementation(libs.androidx.navigationevent.compose)
                implementation(projects.domain)
                implementation(projects.data.catalog)
                implementation(projects.data.user)
                implementation(projects.ui.common)
                implementation(projects.data.core)
                implementation(projects.ui.core)
            }
        }
    }
}
