plugins {
    `kotlin-dsl`
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(17)
    }
}

dependencies {
    compileOnly(libs.android.multiplatform.gradlePlugin)
    compileOnly(libs.kotlin.gradlePlugin)
    compileOnly(libs.compose.gradlePlugin)
    compileOnly(libs.composeCompiler.gradlePlugin)
}

gradlePlugin {
    plugins {
        register("kotlinMultiplatform") {
            id = "com.nesyou.kmp"
            implementationClass = "com.nesyou.popli.gradle.conventions.KotlinMultiplatformConventionPlugin"
        }

        register("kotlinMultiplatformLibrary") {
            id = "com.nesyou.kmp.library"
            implementationClass = "com.nesyou.popli.gradle.conventions.KotlinMultiplatformLibraryPlugin"
        }

        register("AndroidApp") {
            id = "com.nesyou.android.app"
            implementationClass = "com.nesyou.popli.gradle.conventions.AndroidApplicationConventionPlugin"
        }

        register("Compose") {
            id = "com.nesyou.compose"
            implementationClass = "com.nesyou.popli.gradle.conventions.ComposeConventionPlugin"
        }
    }
}
