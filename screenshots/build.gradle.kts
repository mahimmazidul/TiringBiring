plugins {
    alias(libs.plugins.tiringbiring.android.library.compose)
    alias(libs.plugins.paparazzi)
}

android {
    namespace = "com.mahimmazidul.tiringbiring.screenshots"
}

// Paparazzi 2 reads Gradle internals for HTML test reports; Gradle 9 moved them.
tasks.withType<Test>().configureEach {
    reports.html.required = false
}

dependencies {
    implementation(projects.core.domain)
    implementation(projects.core.ui)

    implementation(projects.feature.dashboard)
    implementation(projects.feature.tasks)
    implementation(projects.feature.timers)
    implementation(projects.feature.people)
    implementation(projects.feature.quotes)
    implementation(projects.feature.reminders)

    testImplementation(libs.junit4)
}
