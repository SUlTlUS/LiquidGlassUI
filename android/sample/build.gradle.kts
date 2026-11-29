import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.plugin.serialization")
}
android {
    namespace = "dev.liquidglass.sample"
    compileSdk = 37
    defaultConfig {
        applicationId = "dev.liquidglass.sample"
        minSdk = 33
        targetSdk = 36
        versionCode = 20
        versionName = "1.0.19"
    }
    buildFeatures { compose = true }
    buildTypes {
        release {
            signingConfig = signingConfigs.getByName("debug")
        }
    }
    androidResources {
        // Avoid inflating this large variable font when resolving each weight.
        noCompress += "mi_lan_pro_vf.ttf"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
}
tasks.withType<KotlinCompile>().configureEach {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_21)
        freeCompilerArgs.add("-Xcontext-parameters")
    }
}
dependencies {
    implementation(project(":liquidglass-ios27"))
    implementation("androidx.activity:activity-compose:1.13.0")
    implementation("androidx.startup:startup-runtime:1.2.0")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-core:1.11.0")
    implementation("top.yukonga.miuix.kmp:miuix-nav-android:0.9.4-rc01")
}
