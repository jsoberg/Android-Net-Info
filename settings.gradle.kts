pluginManagement {
    includeBuild("build-logic")

    repositories {
        gradlePluginPortal()
        google()
    }
}

plugins {
    id("local.root.settings")
    // Can't apply these version from the TOML, since they're applied in settings before the TOML is ready to use.

    // See https://plugins.gradle.org/plugin/org.gradle.toolchains.foojay-resolver-convention
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
    // See https://kotlin.github.io/kotlinx-kover/gradle-plugin/aggregated.html
    id("org.jetbrains.kotlinx.kover.aggregation") version "0.9.11"
}

kover {
    enableCoverage()

    reports {
        excludedClasses.addAll(
            "*Module",
            "*TestFixtures",
        )

        excludedProjects.addAll(
            ":base:annotations",
            ":e2e-tests",
            ":test:coroutine-test-ext",
        )

        excludesAnnotatedBy.addAll(
            // Dagger/Hilt
            "*DaggerGenerated*",
            "*Generated*",
            "*Module*",
            "*Provides*",
            // Compose previews
            "*Preview*",
            "*A11yPreview*",
        )
    }
}

include(":app")
include(":base:annotations")
include(":base:logging")
include(":base:types")
include(":e2e-tests")
include(":feature:network-history:data:room")
include(":feature:network-history:domain")
include(":feature:network-info:data:ipconfig")
include(":feature:network-info:data:network-connectivity")
include(":feature:network-info:domain")
include(":feature:network-info:ui")
include(":infra:android-services")
include(":infra:compose-ext")
include(":infra:viewmodel-ext")
include(":shared:resources:drawables")
include(":shared:resources:lottie")
include(":shared:resources:strings")
include(":shared:ui")

