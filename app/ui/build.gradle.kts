import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidMultiplatformLibrary)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

/**
 * Shared Compose surface.
 *
 * Android is the reference implementation; desktop renders the same screens so
 * UI changes can be exercised without an APK. Platform-only capabilities
 * (player surface, file pickers, clipboard, insets) stay in the host modules.
 */
kotlin {
    jvm()

    android {
        namespace = "com.snowballons.tukiwatch.ui"
        compileSdk = libs.versions.android.compileSdk.get().toInt()
        minSdk = libs.versions.android.minSdk.get().toInt()

        compilerOptions {
            jvmTarget = JvmTarget.JVM_11
        }

        // Compose resources are packaged as Android assets; the KMP Android
        // library plugin only provides the assets source set when Android
        // resources are enabled.
        androidResources.enable = true
    }

    sourceSets {
        commonMain.dependencies {
            api(project(":shared"))
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.ui)
            implementation(libs.compose.components.resources)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.coil.compose)
            implementation(libs.coil.network.okhttp)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}

compose.resources {
    publicResClass = true
    packageOfResClass = "com.snowballons.tukiwatch.ui.res"
    generateResClass = always
}
