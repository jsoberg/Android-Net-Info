plugins {
    alias(libs.plugins.local.android.library)
    alias(libs.plugins.local.android.compose)
}

android {
    namespace = "com.soberg.netinfo.shared.ui"
}

dependencies {
    implementation(projects.infra.composeExt)
    implementation(projects.shared.resources.drawables)

    implementation(libs.kotlin.stdlib)

    implementation(libs.bundles.compose.core)
    implementation(libs.androidX.lifecycle.runtime.compose)
}