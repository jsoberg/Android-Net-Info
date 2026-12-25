plugins {
    alias(libs.plugins.local.android.library)
    alias(libs.plugins.local.junit.testable)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.soberg.netinfo.networkhistory.data.room"
}

ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}

dependencies {
    api(projects.feature.networkHistory.domain)
    implementation(projects.base.annotations)

    implementation(libs.kotlin.stdlib)
    implementation(libs.kotlin.coroutines)
    implementation(libs.javax.inject)
    implementation(libs.bundles.room)
    implementation(libs.androidX.paging.runtime)

    ksp(libs.hilt.compiler)
    ksp(libs.androidX.room.compiler)
    implementation(libs.hilt.android)

    testImplementation(libs.bundles.robolectricTest)
    testImplementation(libs.test.kotlin.coroutines)
    testImplementation(libs.test.turbine)
    testImplementation(testFixtures(projects.feature.networkHistory.domain))
}
