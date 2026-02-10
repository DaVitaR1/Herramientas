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
        // Aquí le decimos a Gradle dónde buscar las librerías de la app
        google()        // El almacén de Google
        mavenCentral()  // El almacén más grande y popular (para ExoPlayer)
    }
}
rootProject.name = "PrimerParcial"
include(":app") // Nota las comillas dobles y los parenthesis