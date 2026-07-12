import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kmp.library)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.room3)
}

kotlin {
    jvmToolchain(providers.gradleProperty("worldclock.jdk").get().toInt())

    android {
        namespace = "com.dgmltn.worldclock.data"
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
            api(project(":domain"))
            implementation(libs.room3.runtime)
            implementation(libs.sqlite.bundled)
            implementation(libs.bundles.ktor)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.kermit)
            implementation(libs.koin.core)
        }
        androidMain.dependencies {
            implementation(libs.ktor.client.okhttp)
            implementation(libs.koin.android)
        }
        iosMain.dependencies {
            implementation(libs.ktor.client.darwin)
        }
        jvmMain.dependencies {
            implementation(libs.ktor.client.java)
        }
        jvmTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.ktor.client.mock)
        }
    }
}

room3 {
    schemaDirectory("$projectDir/schemas")
}

dependencies {
    add("kspAndroid", libs.room3.compiler)
    add("kspIosArm64", libs.room3.compiler)
    add("kspIosSimulatorArm64", libs.room3.compiler)
    add("kspJvm", libs.room3.compiler)
}

// Generates MapboxConfig.kt from the MAPBOX_ACCESS_TOKEN Gradle property so the token never
// lives in source. See README.md for setup.
val generateMapboxConfig = tasks.register("generateMapboxConfig") {
    val tokenProvider = providers.gradleProperty("MAPBOX_ACCESS_TOKEN")
    val outDir = layout.buildDirectory.dir("generated/mapbox/kotlin")
    inputs.property("token", tokenProvider).optional(true)
    outputs.dir(outDir)
    doLast {
        val token = tokenProvider.orNull?.takeIf { it.isNotBlank() }
            ?: error("MAPBOX_ACCESS_TOKEN is not set. See README.md for instructions.")
        val file = outDir.get().file("com/dgmltn/worldclock/data/MapboxConfig.kt").asFile
        file.parentFile.mkdirs()
        file.writeText(
            """
            |package com.dgmltn.worldclock.data
            |
            |internal object MapboxConfig {
            |    const val ACCESS_TOKEN = "$token"
            |}
            |
            """.trimMargin()
        )
    }
}

kotlin.sourceSets.commonMain {
    kotlin.srcDir(generateMapboxConfig)
}
