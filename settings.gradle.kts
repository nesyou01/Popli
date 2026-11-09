rootProject.name = "Popli"

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

pluginManagement {
    includeBuild("gradle/build-logic")

    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
    }
}

include(":androidApp")
include(":shared")
include(":data:core")
include(":ui:core")
include(":ui:auth")
include(":ui:navigation")
include(":ui:resources")
include(":data:user")
include(":ui:common")
include(":ui:home")
include(":ui:explore")
include(":ui:activity")
include(":ui:reels")
include(":ui:profile")

include(":data:home")

include(":domain")

include(":data:explore")

include(":data:reels")

include(":ui:browse")

include(":data:notifications")

include(":data:catalog")

include(":data:support")
