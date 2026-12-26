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
        exclusiveContent {
            forRepository {
                maven {
                    name = "LiquidGlassDistribution"
                    url = uri(
                        providers.gradleProperty("liquidglassRepo")
                            .getOrElse(file("../../dist/maven").absolutePath)
                    )
                }
            }
            filter { includeGroup("dev.liquidglass") }
        }
        google()
        mavenCentral()
    }
}

rootProject.name = "LiquidGlassAppTemplate"
include(":app")
