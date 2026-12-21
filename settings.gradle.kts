pluginManagement {
    repositories { google(); mavenCentral(); gradlePluginPortal() }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories { google(); mavenCentral(); maven { url = uri("https://jitpack.io") } }
}
rootProject.name = "LiquidGlassSketch"
include(":liquidglass", ":sample", ":melox-tabbar", ":liquidglass-ios27", ":coui", ":coui-sample")
project(":liquidglass").projectDir = file("android/liquidglass")
project(":melox-tabbar").projectDir = file("android/melox-tabbar")
project(":liquidglass-ios27").projectDir = file("android/liquidglass-ios27")
project(":sample").projectDir = file("android/sample")
project(":coui").projectDir = file("COUI")
project(":coui-sample").projectDir = file("COUI/sample")
