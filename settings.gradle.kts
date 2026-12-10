pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal() // This is the key repository for Kotlin plugins
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "ROADGUARD"
include(":app")