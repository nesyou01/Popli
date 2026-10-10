plugins {
    id("com.nesyou.kmp")
    id("com.nesyou.kmp.library")
}

kotlin {
    android {
        namespace = "com.nesyou.popli.data.core"
    }

    sourceSets {
        commonMain {
            dependencies {
                api(libs.kotlininject.runtime)
            }
        }
    }
}


