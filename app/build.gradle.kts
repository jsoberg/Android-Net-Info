plugins {
    alias(libs.plugins.local.android.app)
    alias(libs.plugins.local.android.compose)
    alias(libs.plugins.hilt)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.soberg.netinfo.android.app"

    defaultConfig {
        applicationId = "com.soberg.netinfo.android.app"
        versionCode = 1
        versionName = "0.1"
    }
}

dependencies {
    implementation(projects.base.annotations)
    implementation(projects.base.logging)
    implementation(projects.feature.networkInfo.data.ipconfig)
    implementation(projects.feature.networkInfo.data.networkConnectivity)
    implementation(projects.feature.networkInfo.domain)
    implementation(projects.feature.networkInfo.ui)
    implementation(projects.infra.composeExt)
    implementation(projects.shared.ui)

    implementation(libs.kotlin.stdlib)
    implementation(libs.kotlin.coroutines)

    implementation(libs.google.material)

    implementation(libs.androidX.activity.compose)
    implementation(libs.androidX.navigation.compose)
    implementation(libs.compose.runtime)
    implementation(libs.bundles.compose.core)

    ksp(libs.hilt.compiler)
    ksp(libs.hilt.android.compiler)
    ksp(libs.kotlin.metadata.jvm)
    implementation(libs.dagger)
    implementation(libs.hilt.android)
    implementation(libs.hilt.navigation.compose)
}