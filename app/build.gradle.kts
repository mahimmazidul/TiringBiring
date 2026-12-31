import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.util.Properties

plugins {
    alias(libs.plugins.tiringbiring.android.application)
    alias(libs.plugins.tiringbiring.android.hilt)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    // The Settings, Licences and onboarding screens live in this module, so the only way to
    // photograph them is to record them from here.
    alias(libs.plugins.paparazzi)
}

val RELEASE_ABIS = listOf("armeabi-v7a", "arm64-v8a", "x86_64")

val keystorePropertiesFile = rootProject.file("keystore.properties")
val keystoreProperties = Properties().apply {
    if (keystorePropertiesFile.exists()) {
        keystorePropertiesFile.inputStream().use { load(it) }
    }
}

/**
 * Signing material comes from the environment first (CI secrets), then `keystore.properties`
 * for a local release build. The same key must sign every release: Android only installs an
 * update in place when the signature matches, otherwise it demands an uninstall.
 */
fun signingValue(environmentVariable: String, propertyKey: String): String? =
    System.getenv(environmentVariable)?.takeIf(String::isNotBlank)
        ?: keystoreProperties.getProperty(propertyKey)?.takeIf(String::isNotBlank)

val releaseStoreFile = signingValue("SIGNING_STORE_FILE", "storeFile")?.let { file(it) }
val releaseStorePassword = signingValue("SIGNING_STORE_PASSWORD", "storePassword")
val releaseKeyAlias = signingValue("SIGNING_KEY_ALIAS", "keyAlias")
val releaseKeyPassword = signingValue("SIGNING_KEY_PASSWORD", "keyPassword")
val hasReleaseSigning = releaseStoreFile?.exists() == true &&
    releaseStorePassword != null && releaseKeyAlias != null && releaseKeyPassword != null

val appVersionCode = (findProperty("versionCode") as String?)?.toIntOrNull()
    ?: libs.versions.versionCode.get().toInt()
val appVersionName = (findProperty("versionName") as String?) ?: libs.versions.versionName.get()

android {
    namespace = "com.mahimmazidul.tiringbiring"

    defaultConfig {
        applicationId = "com.mahimmazidul.tiringbiring"
        versionCode = appVersionCode
        versionName = appVersionName
    }

    signingConfigs {
        if (hasReleaseSigning) {
            create("release") {
                storeFile = releaseStoreFile
                storePassword = releaseStorePassword
                keyAlias = releaseKeyAlias
                keyPassword = releaseKeyPassword
                enableV1Signing = true
                enableV2Signing = true
                enableV3Signing = true
            }
        }
    }

    // One APK per CPU architecture plus a universal fallback, so a phone downloads ~1/3 of
    // the universal size. Every split keeps the same versionCode, applicationId and key.
    splits {
        abi {
            isEnable = true
            reset()
            include(*RELEASE_ABIS.toTypedArray())
            isUniversalApk = true
        }
    }

    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
            isMinifyEnabled = false
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
            signingConfig = if (hasReleaseSigning) {
                signingConfigs.getByName("release")
            } else {
                logger.warn(
                    "No release signing key found; signing the release build with the debug key. " +
                        "Installs signed this way cannot be updated in place by a properly signed build.",
                )
                signingConfigs.getByName("debug")
            }
        }
    }

    buildFeatures {
        compose = true
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
            excludes += "/META-INF/LICENSE*"
        }
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(projects.core.domain)
    implementation(projects.core.data)
    implementation(projects.core.ui)

    implementation(projects.feature.dashboard)
    implementation(projects.feature.tasks)
    implementation(projects.feature.timers)
    implementation(projects.feature.people)
    implementation(projects.feature.quotes)
    implementation(projects.feature.reminders)
    implementation(projects.feature.notes)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.work.runtime.ktx)
    implementation(libs.androidx.glance.appwidget)
    implementation(libs.hilt.navigation.compose)

    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.material3)
    implementation(libs.compose.material.icons.extended)

    // The app module had no unit tests before, so it had no test framework at all; these are the
    // same three the library modules get from their convention plugin.
    // Paparazzi's gallery is JUnit 4; the rest of this module's tests stay on the platform.
    testImplementation(libs.junit4)
    testRuntimeOnly(libs.junit.vintage.engine)
    testImplementation(libs.junit.jupiter)
    testImplementation(libs.truth)
    testRuntimeOnly(libs.junit.platform.launcher)

    debugImplementation(libs.compose.ui.tooling)
    debugImplementation(libs.compose.ui.test.manifest)

    androidTestImplementation(platform(libs.compose.bom))
    androidTestImplementation(libs.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.hilt.android.testing)
    add("kspAndroidTest", libs.hilt.compiler.get())
}

val recordingGallery: Provider<Boolean> =
    providers.gradleProperty("paparazzi.test.record").map(String::toBoolean).orElse(false)

// The settings/licences/onboarding gallery writes pictures for people to look at; it is not an
// assertion and it has no business running on every push.
tasks.withType<Test>().configureEach {
    if (recordingGallery.getOrElse(false).not()) {
        filter {
            excludeTestsMatching("*CatalogGalleryTest*")
            isFailOnNoMatchingTests = false
        }
    }
}
