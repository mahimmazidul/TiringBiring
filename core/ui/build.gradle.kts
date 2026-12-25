plugins {
    alias(libs.plugins.tiringbiring.android.library.compose)
}

android {
    namespace = "com.mahimmazidul.tiringbiring.core.ui"
}

dependencies {
    api(projects.core.domain)

    api(libs.lottie.compose)
    api(libs.coil.compose)

    implementation(libs.androidx.core.ktx)
}
