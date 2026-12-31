plugins {
    alias(libs.plugins.tiringbiring.android.library.compose)
    alias(libs.plugins.tiringbiring.android.hilt)
}

android {
    namespace = "com.mahimmazidul.tiringbiring.feature.notes"
}

dependencies {
    implementation(projects.core.domain)
    implementation(projects.core.ui)

    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.hilt.navigation.compose)
}
