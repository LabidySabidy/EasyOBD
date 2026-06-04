pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://jitpack.io") }
    }
}

rootProject.name = "EasyOBD"

// Core modules
include(":core:model")
include(":core:designsystem")
include(":core:database")
include(":core:obd")
include(":core:data")
include(":core:rules")
include(":core:testing")

// Feature modules
include(":feature:onboarding")
include(":feature:garage")
include(":feature:sessions")
include(":feature:sessiondetail")
include(":feature:charts")
include(":feature:trends")
include(":feature:settings")
include(":feature:recording")
include(":feature:channels")
include(":feature:dtc")

// App
include(":app")
