package com.soberg.gradle.plugin.ext

import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

fun Project.configureJunitJupiter() {
    dependencies {
        val bom = platform(libs.findLibrary("test-junit-jupiter-bom").get())
        testImplementation(bom)
        testImplementation(libs.findLibrary("test-junit-jupiter").get())
        testRuntimeOnly(libs.findLibrary("test-junit-jupiter-launcher").get())
    }
}