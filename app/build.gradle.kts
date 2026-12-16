plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

// Local builds may continue using Android's default debug key. CI must provide
// all four stable-signing values; partial configuration is rejected.
val stableKeystorePath = providers.environmentVariable("RUZHAN_KEYSTORE_PATH").orNull
val stableKeystorePassword = providers.environmentVariable("RUZHAN_KEYSTORE_PASSWORD").orNull
val stableKeyAlias = providers.environmentVariable("RUZHAN_KEY_ALIAS").orNull
val stableKeyPassword = providers.environmentVariable("RUZHAN_KEY_PASSWORD").orNull

val stableSigningValues = listOf(
    stableKeystorePath,
    stableKeystorePassword,
    stableKeyAlias,
    stableKeyPassword
)
val hasAnyStableSigningValue = stableSigningValues.any { !it.isNullOrBlank() }
val hasCompleteStableSigningValues = stableSigningValues.all { !it.isNullOrBlank() }

if (hasAnyStableSigningValue && !hasCompleteStableSigningValues) {
    throw GradleException("Stable Ruzhan signing is partially configured; provide all four RUZHAN signing environment variables.")
}

android {
    namespace = "com.ruzhan.app"
    // Compose 1.13.x (BOM 2026.12.00) AAR metadata requires compiling against
    // Android 17 QPR1 (API 37.1) or later. Minor SDK levels use this nested DSL
    // (supported since AGP 8.13).
    compileSdk {
        version = release(37) {
            minorApiLevel = 1
        }
    }

    signingConfigs {
        if (hasCompleteStableSigningValues) {
            create("stableDistribution") {
                storeFile = file(stableKeystorePath!!)
                storePassword = stableKeystorePassword
                keyAlias = stableKeyAlias
                keyPassword = stableKeyPassword
            }
        }
    }

    defaultConfig {
        applicationId = "com.ruzhan.app"
        // PROVISIONAL BUILD ASSUMPTION - not an owner-approved product decision (D-012 open).
        // minSdk 24 was chosen for the spike only; it also keeps android.icu
        // (API 24+) available for the future Jalali engine evaluation (ADR-003).
        minSdk = 24
        targetSdk = 37
        // INSTALL-01 update-over-existing test candidate.
        versionCode = 3
        versionName = "0.1.2"
    }

    buildTypes {
        getByName("debug") {
            // Stable key is used for distributable CI debug APKs. Developer
            // machines without secrets retain the normal local debug signing key.
            if (hasCompleteStableSigningValues) {
                signingConfig = signingConfigs.getByName("stableDistribution")
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(libs.androidx.activity.compose)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.material3)

    testImplementation(libs.junit)
    // Test-only independent reference engine; excluded from the production APK.
    testImplementation(libs.icu4j)
}
