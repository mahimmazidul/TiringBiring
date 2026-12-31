plugins {
    alias(libs.plugins.tiringbiring.android.library.compose)
    alias(libs.plugins.paparazzi)
}

android {
    namespace = "com.mahimmazidul.tiringbiring.screenshots"
}

val recording: Provider<Boolean> =
    providers.gradleProperty("paparazzi.test.record").map(String::toBoolean).orElse(false)

// Paparazzi 2 reads Gradle internals for HTML test reports; Gradle 9 moved them.
tasks.withType<Test>().configureEach {
    reports.html.required = false

    // The gallery only runs when it records: verifying rendered pixels on a CI runner is a
    // flakiness generator, and the images it writes are for humans, not assertions. The flag
    // has to be read here because the record task drives the same Test task.
    if (recording.getOrElse(false).not()) {
        filter {
            excludeTestsMatching("*GalleryTest*")
            isFailOnNoMatchingTests = false
        }
    }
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
    implementation(projects.feature.notes)

    // The person editor opens a photo picker, and a picker asks the window for a result registry.
    // The gallery hands it a stand-in; that interface lives in activity-compose.
    testImplementation(libs.androidx.activity.compose)
    testImplementation(libs.junit4)
    // Paparazzi's tests are JUnit 4; the rest of the project runs on the platform.
    testRuntimeOnly(libs.junit.vintage.engine)
}
