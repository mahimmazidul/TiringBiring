pluginManagement {
    includeBuild("build-logic")

    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "TiringBiring"

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

include(":app")

include(":core:domain")
include(":core:data")
include(":core:ui")

include(":feature:dashboard")
include(":feature:tasks")
include(":feature:timers")
include(":feature:people")
include(":feature:quotes")
include(":feature:reminders")
include(":feature:notes")

// Renders the real screens to PNG on the JVM for the README and the store listing.
include(":screenshots")
