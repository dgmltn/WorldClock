import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kmp.library)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.compose.compiler)
}

kotlin {
    jvmToolchain(providers.gradleProperty("worldclock.jdk").get().toInt())

    android {
        namespace = "com.dgmltn.worldclock.design"
        compileSdk = providers.gradleProperty("worldclock.compileSdk").get().toInt()
        minSdk = providers.gradleProperty("worldclock.minSdk").get().toInt()
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }
        androidResources {
            enable = true
        }
    }
    iosArm64()
    iosSimulatorArm64()

    sourceSets {
        commonMain.dependencies {
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.ui)
            implementation(libs.compose.material3)
            implementation(libs.compose.ui.tooling.preview)
            implementation(libs.compose.components.resources)
            implementation(libs.kotlinx.datetime)
        }
    }
}

compose.resources {
    packageOfResClass = "com.dgmltn.worldclock.design.resources"
}

dependencies {
    androidRuntimeClasspath(libs.compose.ui.tooling)
}
