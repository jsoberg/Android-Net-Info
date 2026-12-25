plugins {
    alias(libs.plugins.local.kotlin.library)
    alias(libs.plugins.java.testFixtures)
}

dependencies {
    api(projects.feature.networkInfo.domain)
    api(libs.androidX.paging.common)

    implementation(libs.kotlin.coroutines)

    testFixturesApi(testFixtures(projects.base.types))
    testFixturesApi(testFixtures(projects.feature.networkInfo.domain))
}
