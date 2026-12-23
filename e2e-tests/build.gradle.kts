plugins {
    alias(libs.plugins.local.android.test)
}

android {
    namespace = "com.soberg.netinfo.android.e2e"
    targetProjectPath = ":app"
}

dependencies {
    // Test libraries pull an older lifecycle-common than the app; align with the app's version.
    constraints {
        implementation(libs.androidX.lifecycle.common)
    }

    implementation(libs.test.androidx.junit)
    implementation(libs.test.androidx.runner)
    implementation(libs.test.androidx.uiautomator)
}
