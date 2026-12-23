plugins {
    alias(libs.plugins.local.android.library)
    alias(libs.plugins.local.android.compose)
    alias(libs.plugins.local.junit.testable)
    alias(libs.plugins.ksp)
}

dependencies {
    implementation(projects.feature.networkInfo.domain)
    implementation(projects.infra.androidServices)
    implementation(projects.infra.composeExt)
    implementation(projects.shared.resources.drawables)
    implementation(projects.shared.resources.lottie)
    implementation(projects.shared.resources.strings)
    implementation(projects.shared.ui)

    implementation(libs.bundles.compose.core)
    implementation(libs.lottie.compose)
    implementation(libs.orbit.viewmodel)

    ksp(libs.hilt.compiler)
    implementation(libs.hilt.android)

    testImplementation(libs.bundles.unitTest)
    testImplementation(libs.test.kotlin.coroutines)
    testImplementation(libs.orbit.test)
    testImplementation(testFixtures(projects.feature.networkInfo.domain))
}

android {
    namespace = "com.soberg.netinfo.android.ui"
}
