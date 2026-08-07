// Top-level build file for configuration shared by project modules.

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.ksp) apply false

    id("org.jetbrains.kotlin.plugin.compose") version "2.3.21" apply false
}