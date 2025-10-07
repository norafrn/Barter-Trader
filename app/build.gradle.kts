plugins {
    id("com.android.application")
    id("kotlin-android")
    id("com.google.gms.google-services")  // Apply Google Services plugin
}

android {
    namespace = "com.example.group7_bartertrade"
    compileSdk = 34
    buildToolsVersion = "34.0.0"

    defaultConfig {
        applicationId = "com.example.group7_bartertrade"
        minSdk = 33
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
dependencies {
    // Main dependencies
    implementation(libs.android.maps.utils)
    implementation(libs.firebase.analytics.ktx)
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    implementation(libs.firebase.database)
    implementation(libs.firebase.auth)
    implementation(libs.firebase.ui.database)
    implementation(libs.uiautomator)
    implementation(libs.firebase.messaging)

    // Unit test dependencies
    implementation(libs.play.services.maps)
    implementation(libs.play.services.location)
    testImplementation(libs.junit)
    testImplementation(libs.mockito.core)
    testImplementation(libs.robolectric)
    testImplementation(libs.core)        // androidx.test:core
    testImplementation(libs.core.ktx)    // androidx.test:core-ktx
    testImplementation(libs.ext.junit)   // androidx.test.ext:junit
    testImplementation(libs.espresso.core)
    testImplementation(libs.espresso.intents)
    testImplementation(libs.mockito.inline)
    testImplementation(libs.test.rules)

    // Instrumented test dependencies
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.test.rules)
    androidTestImplementation(libs.test.runner)
    androidTestImplementation(libs.uiautomator)
    androidTestImplementation(libs.mockito.core)
    androidTestImplementation(libs.espresso.intents)
}