// Proof of concept only: fills page 4 of a template chosen on the phone, with fictional data.
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
}

android {
    namespace = "ph.pdseasy.pdfpoc"
    compileSdk = 35

    defaultConfig {
        applicationId = "ph.pdseasy.pdfpoc"
        minSdk = 26
        targetSdk = 35
        versionCode = System.getenv("GITHUB_RUN_NUMBER")?.toInt() ?: 1
        versionName = "trial-$versionCode"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    // "conly" has no PDF library; it exists to measure what PdfBox-Android adds to the APK.
    flavorDimensions += "library"
    productFlavors {
        create("both") { dimension = "library" }
        create("conly") { dimension = "library" }
    }

    packaging { resources.excludes += "META-INF/versions/**" }
    testOptions { unitTests.isIncludeAndroidResources = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}

dependencies {
    "bothImplementation"("com.tom-roush:pdfbox-android:2.0.27.0")

    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
    testImplementation(libs.test.core)

    androidTestImplementation(libs.junit)
    androidTestImplementation(libs.test.core)
    androidTestImplementation("androidx.test:runner:1.6.2")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
}
