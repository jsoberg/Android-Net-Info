package com.soberg.gradle

import org.gradle.api.JavaVersion
import org.gradle.jvm.toolchain.JavaLanguageVersion
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinVersion

object Versions {

    object Android {
        object Sdk {
            const val Min = 24
            const val Compile = 37
            const val CompileMinor = 2
            const val Target = 36
        }
    }

    object Java {
        val sourceCompatibility = JavaVersion.VERSION_25
        val targetCompatibility = sourceCompatibility
        val toolchainVersion: JavaLanguageVersion =
            JavaLanguageVersion.of(sourceCompatibility.toString())
    }

    // See https://kotlinlang.org/docs/gradle-compiler-options.html#types-for-compiler-options
    object Kotlin {
        val jvmTarget = JvmTarget.JVM_25
        val languageVersion = KotlinVersion.KOTLIN_2_5
    }
}