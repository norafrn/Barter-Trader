// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
}

buildscript {
    repositories {
        google()
        mavenCentral()
    }

    dependencies {
        classpath(libs.gradle)  // Ensure using the latest version
        classpath(libs.kotlin.gradle.plugin)  // Ensure using the latest version
        classpath(libs.google.services)  // Google Services plugin
    }
}