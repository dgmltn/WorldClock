plugins {
    alias(libs.plugins.android.application)
    // AGP 9 provides built-in Kotlin support — do not apply the Kotlin Android plugin.
    alias(libs.plugins.compose.compiler)
}

android {
    namespace = "com.dgmltn.worldclock"
    compileSdk = providers.gradleProperty("worldclock.compileSdk").get().toInt()

    defaultConfig {
        applicationId = "com.dgmltn.worldclock"
        minSdk = providers.gradleProperty("worldclock.minSdk").get().toInt()
        targetSdk = providers.gradleProperty("worldclock.targetSdk").get().toInt()
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin {
    jvmToolchain(providers.gradleProperty("worldclock.jdk").get().toInt())
}

dependencies {
    implementation(project(":ui"))
    implementation(project(":data"))
    implementation(project(":domain"))
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.compose.runtime)
    implementation(libs.compose.ui)
    implementation(libs.koin.core)
    implementation(libs.koin.android)
}
