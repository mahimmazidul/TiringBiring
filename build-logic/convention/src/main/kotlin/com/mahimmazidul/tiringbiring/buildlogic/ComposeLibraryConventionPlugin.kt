package com.mahimmazidul.tiringbiring.buildlogic

import com.android.build.api.dsl.LibraryExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies

class ComposeLibraryConventionPlugin : Plugin<Project> {

    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("tiringbiring.android.library")
            pluginManager.apply("org.jetbrains.kotlin.plugin.compose")

            extensions.configure<LibraryExtension> {
                buildFeatures {
                    compose = true
                }
            }

            dependencies {
                add("implementation", platform(libs.library("compose-bom").get()))
                add("implementation", libs.library("compose-ui").get())
                add("implementation", libs.library("compose-ui-graphics").get())
                add("implementation", libs.library("compose-foundation").get())
                add("implementation", libs.library("compose-animation").get())
                add("implementation", libs.library("compose-material3").get())
                add("implementation", libs.library("compose-material-icons-extended").get())
                add("implementation", libs.library("compose-ui-tooling-preview").get())
                add("implementation", libs.library("androidx-lifecycle-runtime-compose").get())

                add("debugImplementation", libs.library("compose-ui-tooling").get())
                add("debugImplementation", libs.library("compose-ui-test-manifest").get())
            }
        }
    }
}
