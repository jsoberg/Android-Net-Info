package com.soberg.gradle.plugin.ext

import com.soberg.gradle.Versions
import org.gradle.api.Project
import org.gradle.api.tasks.compile.JavaCompile
import org.gradle.jvm.toolchain.JavaToolchainService
import org.gradle.kotlin.dsl.getByType
import org.gradle.kotlin.dsl.withType

// See https://docs.gradle.org/current/userguide/toolchains.html
internal fun Project.configureJavaToolchain() {
    java {
        toolchain {
            languageVersion.set(Versions.Java.toolchainVersion)
        }
    }
    val javaToolchains = extensions.getByType<JavaToolchainService>()
    tasks.withType<JavaCompile>().configureEach {
        javaCompiler.set(
            javaToolchains.compilerFor {
                languageVersion.set(Versions.Java.toolchainVersion)
            },
        )
    }
}