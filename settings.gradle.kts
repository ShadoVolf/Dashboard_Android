pluginManagement {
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

rootProject.name = "Dashboard_Android"

include(":app")
include(":core:common")
include(":core:database")
include(":core:ui")
include(":feature:auth")
include(":feature:archive")
include(":feature:protocol")
include(":feature:temperature")
include(":feature:specification")
include(":feature:tempprofile")
