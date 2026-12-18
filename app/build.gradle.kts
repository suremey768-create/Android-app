plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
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
    compileSdk {
        version = release(37) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = "com.ruzhan.app"
        // PROVISIONAL BUILD ASSUMPTION - D-012 remains open.
        minSdk = 24
        targetSdk = 37
        versionCode = 3
        versionName = "0.1.2"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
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

    buildTypes {
        getByName("debug") {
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

ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}

dependencies {
    implementation(libs.androidx.activity.compose)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.material3)

    // Room persistence for local calendar events.
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
    // EventValidator uses ICU4J at runtime for Unicode grapheme-safe limits.
    implementation(libs.icu4j)

    testImplementation(libs.junit)

    androidTestImplementation(libs.androidx.test.core)
    androidTestImplementation(libs.androidx.test.junit)
    androidTestImplementation(libs.androidx.test.runner)
}
