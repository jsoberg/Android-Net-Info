package com.soberg.gradle.plugin.config

import com.soberg.gradle.TestRunners
import com.soberg.gradle.Versions
import com.soberg.gradle.plugin.ext.androidCommon
import com.soberg.gradle.plugin.ext.kotlinAndroid
import org.gradle.api.Project

internal fun Project.configureAndroidCommon() {
    androidCommon {
        compileOptions.apply {
            sourceCompatibility = Versions.Java.sourceCompatibility
            targetCompatibility = Versions.Java.targetCompatibility
        }

        kotlinAndroid {
            compilerOptions {
                jvmTarget.set(Versions.Kotlin.jvmTarget)
                languageVersion.set(Versions.Kotlin.languageVersion)
                allWarningsAsErrors.set(false)
            }
        }

        compileSdk {
            version = release(Versions.Android.Sdk.Compile) {
                minorApiLevel = Versions.Android.Sdk.CompileMinor
            }
        }
        defaultConfig.apply {
            minSdk = Versions.Android.Sdk.Min
            testInstrumentationRunner = TestRunners.androidJUnit
        }

        testOptions.unitTests.isIncludeAndroidResources = true
    }
}