// Top-level build file for the Ruzhan first-APK feasibility spike.
// AGP 9.x ships with built-in Kotlin support; Compose and KSP remain plugins.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.ksp) apply false
}
