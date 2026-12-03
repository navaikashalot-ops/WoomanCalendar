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
        // RuStore SDK (старый artifactory-external.vkpartner.ru отключён 30.09.2026)
        maven("https://nexus-external.rustore.ru/repository/maven-rustore-exposed")
    }
}
rootProject.name = "MyCycle"
include(":app")
