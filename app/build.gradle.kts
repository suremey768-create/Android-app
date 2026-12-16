plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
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

    defaultConfig {
        applicationId = "com.ruzhan.app"
        // PROVISIONAL BUILD ASSUMPTION - not an owner-approved product decision (D-012 open).
        // minSdk 24 was chosen for the spike only; it also keeps android.icu
        // (API 24+) available for the future Jalali engine evaluation (ADR-003).
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "0.1.0"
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
