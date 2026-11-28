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
        versionCode = providers.gradleProperty("worldclock.versionCode").get().toInt()
        versionName = providers.gradleProperty("worldclock.versionName").get()
    }

    // Release signing comes from the environment, which only the release workflow sets. Without
    // it, release builds come out unsigned.
    val keystore = providers.environmentVariable("ANDROID_KEYSTORE_FILE").orNull
    if (keystore != null) {
        signingConfigs {
            create("release") {
                storeFile = file(keystore)
                storePassword = providers.environmentVariable("ANDROID_KEYSTORE_PASSWORD").get()
                keyAlias = providers.environmentVariable("ANDROID_KEY_ALIAS").get()
                keyPassword = providers.environmentVariable("ANDROID_KEY_PASSWORD").get()
            }
        }
        buildTypes { getByName("release") { signingConfig = signingConfigs.getByName("release") } }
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
