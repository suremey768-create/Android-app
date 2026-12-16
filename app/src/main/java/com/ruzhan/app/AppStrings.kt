package com.ruzhan.app

/**
 * Static, locale-independent strings for the first feasibility spike.
 *
 * This is intentionally trivial: the spike only needs to prove that the
 * Kotlin toolchain, the Compose UI, JVM unit tests, Android lint, and the
 * debug APK pipeline all work end to end in the cloud workflow.
 */
object AppStrings {

    /** Working product name (decision D-001, provisional). */
    const val APP_NAME: String = "روژان"

    /** Simple, deterministic Persian welcome message. */
    fun welcomeMessage(): String = "به روژان خوش آمدید"
}
