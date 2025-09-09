import com.android.build.gradle.internal.dsl.NdkOptions

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.mapsplatform.secrets.plugin)
    alias(libs.plugins.hilt.android)
    alias(libs.plugins.ksp)
    alias(libs.plugins.google.services)
    alias(libs.plugins.firebase.crashlytics)
}

android {
    namespace = "com.istudio.tunify"
    compileSdk = libs.versions.projectCompileSdkVersion.get().toInt()

    defaultConfig {
        applicationId = "com.istudio.tunify"
        minSdk = libs.versions.projectMinSdkVersion.get().toInt()
        targetSdk = libs.versions.projectTargetSdkVersion.get().toInt()
        versionCode = libs.versions.projectVersionCode.get().toInt()
        versionName = libs.versions.projectVersionName.get()

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        debug {
            // Explicitly disable shrinking/obfuscation
            isMinifyEnabled = false
        }
        release {
            // Enable shrinking/obfuscation for release builds
            isMinifyEnabled = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            ndk {
                // Kotlin DSL
                debugSymbolLevel = "SYMBOL_TABLE"
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = libs.versions.jvmTarget.get()
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    // Modules attached
    implementation(projects.core.presentation.designsystem)
    implementation(projects.features.radio)
    implementation(projects.core.preferences)
    implementation(projects.core.common)
    implementation(projects.core.logger)
    implementation(projects.core.appupdate)
    implementation(projects.core.presentation.designsystem)
    implementation(projects.core.presentation.ui)
    implementation(projects.core.location)

    implementation(libs.androidx.appcompat)

    // Firebase
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.crashlytics)

    // Core dependencies
    implementation(libs.bundles.activitycore)

    // Media Casting
    implementation(libs.bundles.media.casting)

    // Hilt
    implementation(libs.dagger.hilt)
    implementation(libs.androidx.room.runtime.android)
    ksp(libs.dagger.hilt.compiler)

    // Location
    implementation(libs.google.android.gms.play.services.location)

    // Timber
    implementation(libs.timber)

    // Coil
    implementation(libs.coil.compose)

    // Testing
    testImplementation(libs.junit)
    androidTestImplementation(libs.bundles.testing)

    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}

/**
 * Hilt Integration : https://stackoverflow.com/a/79413445/1083093
 */