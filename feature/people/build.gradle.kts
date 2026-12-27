plugins {
    alias(libs.plugins.tiringbiring.android.library.compose)
    alias(libs.plugins.tiringbiring.android.hilt)
}

android {
    namespace = "com.mahimmazidul.tiringbiring.feature.people"
}

dependencies {
    implementation(projects.core.domain)
    implementation(projects.core.ui)

    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.hilt.navigation.compose)
}
