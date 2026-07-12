import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kmp.library)
}

kotlin {
    jvmToolchain(providers.gradleProperty("worldclock.jdk").get().toInt())

    android {
        namespace = "com.dgmltn.worldclock.domain"
        compileSdk = providers.gradleProperty("worldclock.compileSdk").get().toInt()
        minSdk = providers.gradleProperty("worldclock.minSdk").get().toInt()
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }
    }
    iosArm64()
    iosSimulatorArm64()
    jvm()

    sourceSets {
        commonMain.dependencies {
            api(libs.kotlinx.coroutines.core)
            api(libs.kotlinx.datetime)
            implementation(libs.kastro)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}
