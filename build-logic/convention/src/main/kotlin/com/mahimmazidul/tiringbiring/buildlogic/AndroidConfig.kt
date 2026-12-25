package com.mahimmazidul.tiringbiring.buildlogic

import com.android.build.api.dsl.ApplicationExtension
import com.android.build.api.dsl.LibraryExtension
import org.gradle.api.JavaVersion
import org.gradle.api.Project
import org.gradle.api.artifacts.MinimalExternalModuleDependency
import org.gradle.api.artifacts.VersionCatalog
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.api.provider.Provider
import org.gradle.kotlin.dsl.getByType

internal const val JDK_TARGET = 17

internal val Project.libs: VersionCatalog
    get() = extensions.getByType<VersionCatalogsExtension>().named("libs")

internal fun VersionCatalog.intVersion(alias: String): Int =
    findVersion(alias).orElseThrow { IllegalStateException("Missing version alias: $alias") }
        .requiredVersion
        .toInt()

internal fun VersionCatalog.stringVersion(alias: String): String =
    findVersion(alias).orElseThrow { IllegalStateException("Missing version alias: $alias") }
        .requiredVersion

internal fun VersionCatalog.library(alias: String): Provider<MinimalExternalModuleDependency> =
    findLibrary(alias).orElseThrow { IllegalStateException("Missing library alias: $alias") }

internal fun LibraryExtension.configureTiringAndroidLibrary(libs: VersionCatalog) {
    compileSdk {
        version = release(libs.intVersion("compileSdk")) {
            minorApiLevel = libs.intVersion("compileSdkMinor")
        }
    }

    defaultConfig {
        minSdk = libs.intVersion("minSdk")
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    testOptions {
        unitTests {
            isIncludeAndroidResources = true
            all { it.useJUnitPlatform() }
        }
    }

    buildFeatures {
        buildConfig = false
    }
}

internal fun ApplicationExtension.configureTiringAndroidApplication(libs: VersionCatalog) {
    compileSdk {
        version = release(libs.intVersion("compileSdk")) {
            minorApiLevel = libs.intVersion("compileSdkMinor")
        }
    }

    defaultConfig {
        minSdk = libs.intVersion("minSdk")
        targetSdk = libs.intVersion("targetSdk")
        versionCode = libs.intVersion("versionCode")
        versionName = libs.stringVersion("versionName")
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables.useSupportLibrary = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        buildConfig = false
    }

    testOptions {
        unitTests {
            isIncludeAndroidResources = true
            all { it.useJUnitPlatform() }
        }
    }
}
