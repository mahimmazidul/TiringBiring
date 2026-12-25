plugins {
    alias(libs.plugins.tiringbiring.jvm.library)
}

dependencies {
    api(libs.kotlinx.coroutines.core)
    api(libs.kotlinx.datetime)
    implementation(libs.javax.inject)
}
