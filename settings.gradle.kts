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
rootProject.name = "clma-native-plugins"
include(":plugin-api-stub", ":text-kit", ":hash-kit", ":json-kit", ":uuid-kit", ":regex-kit", ":unit-kit", ":color-kit", ":fetch-kit", ":qr-kit", ":image-kit")
