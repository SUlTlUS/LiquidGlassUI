plugins {
    id("com.android.library") version "9.3.1" apply false
    id("com.android.application") version "9.3.1" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.4.10" apply false
    id("org.jetbrains.kotlin.plugin.serialization") version "2.4.10" apply false
}

// One consumer dependency; Gradle/Maven metadata carries the two shared rendering backends.
subprojects {
    if (name in setOf("liquidglass", "melox-tabbar", "liquidglass-ios27", "coui")) {
        val libraryProject = this
        group = "dev.liquidglass"
        version = "2.1.7"
        plugins.withId("maven-publish") {
            gradle.projectsEvaluated {
                libraryProject.extensions.configure<PublishingExtension> {
                    publications.create<MavenPublication>("release") {
                        from(libraryProject.components["release"])
                        artifactId = when (libraryProject.name) {
                            "liquidglass" -> "liquidglass-core"
                            "melox-tabbar" -> "liquidglass-navigation"
                            "coui" -> "coui-native"
                            else -> "liquidglass-ui"
                        }
                        pom {
                            val isCoui = libraryProject.name == "coui"
                            name.set(if (isCoui) "COUI Native System Components" else "LiquidGlass UI")
                            description.set(
                                if (isCoui) "Declarative Compose wrappers directly invoking ColorOS 17 system COUI components on Android 13+"
                                else "Native Compose liquid glass components for Android 13+, with iOS 26 and 27 styles"
                            )
                            url.set("https://github.com/SUlTlUS/LiquidGlassUI")
                            licenses {
                                license {
                                    val apache = libraryProject.name in setOf("liquidglass", "coui")
                                    name.set(if (apache) "Apache License 2.0" else "GNU General Public License v3.0")
                                    url.set(if (apache) "https://www.apache.org/licenses/LICENSE-2.0" else "https://www.gnu.org/licenses/gpl-3.0.html")
                                }
                            }
                        }
                    }
                    repositories.maven {
                        name = "LocalDistribution"
                        url = uri(rootProject.layout.projectDirectory.dir("dist/maven"))
                    }
                }
            }
        }
    }
}

tasks.register("packageLibrary") {
    group = "distribution"
    description = "Build AARs, sources and transitive Maven metadata in dist/maven; does not upload."
    dependsOn(":liquidglass:publishReleasePublicationToLocalDistributionRepository",
        ":melox-tabbar:publishReleasePublicationToLocalDistributionRepository",
        ":liquidglass-ios27:publishReleasePublicationToLocalDistributionRepository")
}

tasks.register("packageCouiLibrary") {
    group = "distribution"
    description = "Build COUI native AAR, sources and Maven metadata in dist/maven; does not upload."
    dependsOn(":coui:publishReleasePublicationToLocalDistributionRepository")
}

tasks.register<Exec>("verifyDebugArtifacts") {
    group = "verification"
    description = "Reject AAR/APK files missing the framework's runtime class definitions."
    dependsOn(":liquidglass:assembleDebug", ":liquidglass-ios27:assembleDebug", ":sample:packageDebug")
    workingDir(rootDir)
    commandLine("powershell.exe", "-NoProfile", "-File", "tools/verify/verify-android-artifacts.ps1")
}

tasks.register<Exec>("verifyIos27Merge") {
    group = "verification"
    description = "Verify the complete iOS 27 import and preserved iOS 26 runtime."
    workingDir(rootDir)
    commandLine("node", "tools/verify/verify-ios27-merge.mjs")
}

tasks.register<Exec>("verifyLiquidGlassSpec") {
    group = "verification"
    description = "Verify the project-specific LiquidGlass modification boundaries and UI guards."
    workingDir(rootDir)
    commandLine("node", "tools/verify/verify-liquidglass-spec.mjs")
}
