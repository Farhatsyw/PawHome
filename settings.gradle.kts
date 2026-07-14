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
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven {
            url = uri("https://api.mapbox.com/downloads/v2/releases/maven")
            // Read MAPBOX_ACCESS_TOKEN for authentication (or public token depending on setup)
            // Typically downloading SDK uses Mapbox Secret Token (sk.*) or Public Token
            credentials {
                username = "mapbox"
                // Usually downloads require sk. token, let's read MAPBOX_ACCESS_TOKEN from local.properties
                val localProps = java.util.Properties()
                val localPropsFile = settingsDir.resolve("local.properties")
                if (localPropsFile.exists()) {
                    localPropsFile.inputStream().use { localProps.load(it) }
                }
                password = localProps.getProperty("MAPBOX_ACCESS_TOKEN") ?: ""
            }
        }
    }
}

rootProject.name = "PawHome"
include(":app")
 