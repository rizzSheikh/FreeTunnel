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
    }
}

rootProject.name = "FreeTunnel"
include(":app")

// OpenVPN engine: git submodule of schwabe/ics-openvpn (see docs/OPENVPN_SETUP.md).
// Included only once it has been cloned, so the project still syncs before that.
if (file("openvpn/main").exists()) {
    include(":openvpn")
    project(":openvpn").projectDir = file("openvpn/main")
}
