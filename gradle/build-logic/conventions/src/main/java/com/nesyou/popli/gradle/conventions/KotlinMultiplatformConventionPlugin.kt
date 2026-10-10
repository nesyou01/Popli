package com.nesyou.popli.gradle.conventions

import com.nesyou.popli.gradle.conventions.utils.configureJava
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.getByType
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import org.jetbrains.kotlin.gradle.plugin.KotlinPlatformType

class KotlinMultiplatformConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        val isRoot = target.name == "root"

        with(pluginManager) {
            apply("org.jetbrains.kotlin.multiplatform")
        }

        extensions.configure<KotlinMultiplatformExtension> {
            listOf(
                iosArm64(),
                iosSimulatorArm64()
            ).forEach { iosTarget ->
                iosTarget.binaries.framework {
                    baseName = "Shared"
                    isStatic = true

                    if (isRoot) {
                        export(project(":data:connection"))
                    }
                }
            }

            configureJava()

            targets.configureEach {
                compilations.configureEach {
                    compileTaskProvider.configure {
                        compilerOptions {
                            freeCompilerArgs.add("-Xexpect-actual-classes")
                        }
                    }
                }
            }
        }
    }
}


fun Project.addKspDependencyForAllTargets(dependencyNotation: Any) {
    val kmpExtension = extensions.getByType<KotlinMultiplatformExtension>()
    dependencies {
        kmpExtension.targets
            .asSequence()
            .filter { target ->
                target.platformType != KotlinPlatformType.common
            }
            .forEach { target ->
                add(
                    "ksp${
                        target.targetName
                            .replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
                    }",
                    dependencyNotation,
                )
            }
    }
}