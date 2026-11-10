plugins {
    id("com.nesyou.kmp")
    id("com.nesyou.kmp.library")
}

kotlin {
    android {
        namespace = "com.nesyou.popli.domain"
    }

    sourceSets.commonMain.dependencies {
        api(libs.coroutines.core)
    }
}
