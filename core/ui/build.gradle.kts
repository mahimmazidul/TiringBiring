plugins {
    alias(libs.plugins.tiringbiring.android.library.compose)
    alias(libs.plugins.paparazzi)
}

android {
    namespace = "com.mahimmazidul.tiringbiring.core.ui"
}

// Paparazzi 2 reads Gradle internals for HTML test reports; Gradle 9 moved them.
tasks.withType<Test>().configureEach {
    reports.html.required = false
}

dependencies {
    api(projects.core.domain)

    api(libs.lottie.compose)
    api(libs.coil.compose)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)

    testImplementation(libs.junit4)

    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.truth)
}
