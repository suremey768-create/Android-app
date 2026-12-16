// Top-level build file for the Ruzhan first-APK feasibility spike.
//
// AGP 9.x ships with built-in Kotlin support, so no separate
// org.jetbrains.kotlin.android plugin is declared. The Compose compiler
// plugin (org.jetbrains.kotlin.plugin.compose) is still required and is
// pinned in gradle/libs.versions.toml together with all other versions.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
}
