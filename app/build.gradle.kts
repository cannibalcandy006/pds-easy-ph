plugins {
    alias(libs.plugins.ksp)
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "ph.pdseasy"
    compileSdk = 35

    defaultConfig {
        applicationId = "ph.pdseasy"
        minSdk = 26
        targetSdk = 35
        // Each CI build gets a higher number, so a new test APK installs over the old one.
        val build = System.getenv("GITHUB_RUN_NUMBER")?.toInt()
        versionCode = build ?: 1
        versionName = "0.1.0" + (build?.let { "-test.$it" } ?: "")
    }

    // CI supplies one fixed debug key; a different key would force an uninstall, which erases data.
    System.getenv("PDS_DEBUG_KEYSTORE")?.let { path ->
        signingConfigs.getByName("debug") {
            storeFile = file(path)
            // One password opens both the store and the key (PKCS12).
            val password = System.getenv("PDS_DEBUG_KEYSTORE_PASSWORD")?.ifEmpty { null } ?: "android"
            storePassword = password
            keyPassword = password
        }
    }

    buildFeatures { compose = true }
    testOptions { unitTests.isIncludeAndroidResources = true }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}

// Room writes one schema file per database version. Commit them: migrations are checked against them.
ksp { arg("room.schemaLocation", "$projectDir/schemas") }

dependencies {
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.material3)
    implementation(libs.activity.compose)
    implementation(libs.lifecycle.viewmodel.compose)
    implementation(libs.lifecycle.runtime.compose)
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    ksp(libs.room.compiler)

    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
    testImplementation(libs.test.core)
    testImplementation(libs.coroutines.test)
    testImplementation(platform(libs.compose.bom))
    testImplementation(libs.compose.ui.test)
    debugImplementation(libs.compose.ui.test.manifest)
}
