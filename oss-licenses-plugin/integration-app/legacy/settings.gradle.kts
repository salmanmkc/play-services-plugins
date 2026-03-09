pluginManagement {
    repositories {
        val localRepo = file("../build/repo")
        if (localRepo.exists()) {
            maven { url = uri(localRepo) }
        }
        mavenLocal()
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        val repoPath = providers.gradleProperty("libraryRepoPath").orNull
        if (repoPath != null) {
            println("Registering libraryRepoPath: $repoPath")
            maven { url = uri("file://$repoPath") }
        }
        val localRepo = file("../../build/repo")
        if (localRepo.exists()) {
            maven { url = uri(localRepo) }
        }
        mavenLocal()
        google()
        mavenCentral()
    }
}
rootProject.name = "IntegrationApp"
include(":app")
project(":app").projectDir = file("../app")
