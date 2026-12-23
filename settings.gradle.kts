// Der Google-Spiegel von Maven Central steht vorn, weil Maven Central viele Anfragen in kurzer Zeit drosselt.
pluginManagement {
    repositories {
        maven("https://maven-central.storage-download.googleapis.com/maven2")
        gradlePluginPortal()
        mavenCentral()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        maven("https://maven-central.storage-download.googleapis.com/maven2")
        mavenCentral()
        google()
    }
}

rootProject.name = "outline-splitter-desktop"
