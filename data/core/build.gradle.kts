import com.nesyou.popli.gradle.conventions.addKspDependencyForAllTargets

plugins {
    id("com.nesyou.kmp")
    id("com.nesyou.kmp.library")

    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.room)
}

kotlin {
    android {
        namespace = "com.nesyou.popli.data.core"
    }

    sourceSets {
        commonTest.dependencies {
            implementation(kotlin("test"))
            implementation(libs.coroutines.test)
        }
        commonMain {
            dependencies {
                api(libs.room.runtime)
                implementation(libs.sqlite.bundled)
                api(projects.domain)
                implementation(libs.paging.common)

                api(libs.kotlininject.runtime)

                api(libs.coroutines.core)

                implementation(libs.ktor.client.core)

                implementation(libs.datastore)
            }
        }
    }
}

addKspDependencyForAllTargets(libs.room.compiler)

room {
    schemaDirectory("$projectDir/schemas")
}
