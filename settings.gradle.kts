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
rootProject.name = "Tawk"
include(":app")
include(":familia")

// Protótipo de separar quem falou. Só entra com o motor de voz já baixado (.github/workflows/prototipo-vozes.yml).
if (file("prototipo-vozes/libs/sherpa-onnx.aar").exists()) include(":prototipo-vozes")
