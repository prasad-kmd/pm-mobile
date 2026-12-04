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
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "pm-mobile"

include(":app")
include(":core:common")
include(":core:design-system")
include(":core:network")
include(":core:database")
include(":core:model")
include(":core:auth")
include(":core:repository")
include(":feature:home")
include(":feature:cinema")
include(":feature:settings")
