plugins {
    alias(libs.plugins.tiringbiring.android.library.compose)
    alias(libs.plugins.paparazzi)
}

android {
    namespace = "com.mahimmazidul.tiringbiring.core.ui"
}

dependencies {
    api(projects.core.domain)

    api(libs.lottie.compose)
    api(libs.coil.compose)

    implementation(libs.androidx.core.ktx)

    testImplementation(libs.junit4)
}
