plugins {
    id("com.nesyou.android.app")
    id("com.nesyou.compose")

    alias(libs.plugins.ksp)
}

android {
    namespace = "com.nesyou.popli"

    defaultConfig {
        applicationId = "com.nesyou.popli"
        versionCode = 1
        versionName = "1.0"
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
}

dependencies {
    implementation(projects.shared)

    implementation(libs.androidx.activity.compose)

    ksp(libs.kotlininject.compiler)
}

ksp {
    arg("me.tatarka.inject.generateCompanionExtensions", "true")
}

