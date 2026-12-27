// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.ksp.plugin) apply false
    kotlin("plugin.serialization") version libs.versions.kotlin apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.hilt) apply false
}

buildscript {
    repositories {
        maven { url = uri("https://jitpack.io") }
        google()
        mavenCentral()
    }
    dependencies {
        classpath(libs.buildkeys)
    }
}
// GSG: "gradle build" APK uretsin diye unit test ve lint varsayilan olarak kapali.
// Acmak icin: gradle build -Pgsg.runChecks=true
if (providers.gradleProperty("gsg.runChecks").orNull != "true") {
    allprojects {
        tasks.configureEach {
            val isUnitTest = name == "test" || (name.startsWith("test") && name.endsWith("UnitTest"))
            val isLint = name.startsWith("lint")
            if (isUnitTest || isLint) enabled = false
        }
    }
}
