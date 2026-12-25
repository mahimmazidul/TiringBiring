import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    `kotlin-dsl`
}

group = "com.mahimmazidul.tiringbiring.buildlogic"

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    compileOnly(libs.android.gradlePlugin)
    compileOnly(libs.kotlin.gradlePlugin)
    compileOnly(libs.ksp.gradlePlugin)
}

gradlePlugin {
    plugins {
        register("androidApplication") {
            id = "tiringbiring.android.application"
            implementationClass = "com.mahimmazidul.tiringbiring.buildlogic.AndroidApplicationConventionPlugin"
        }
        register("androidLibrary") {
            id = "tiringbiring.android.library"
            implementationClass = "com.mahimmazidul.tiringbiring.buildlogic.AndroidLibraryConventionPlugin"
        }
        register("androidLibraryCompose") {
            id = "tiringbiring.android.library.compose"
            implementationClass = "com.mahimmazidul.tiringbiring.buildlogic.ComposeLibraryConventionPlugin"
        }
        register("androidHilt") {
            id = "tiringbiring.android.hilt"
            implementationClass = "com.mahimmazidul.tiringbiring.buildlogic.HiltConventionPlugin"
        }
        register("jvmLibrary") {
            id = "tiringbiring.jvm.library"
            implementationClass = "com.mahimmazidul.tiringbiring.buildlogic.JvmLibraryConventionPlugin"
        }
    }
}
