import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
    alias(libs.plugins.kotlin.serialization)
}

// Firebase is optional at build time: without google-services.json the app runs with a local guest identity.
if (file("google-services.json").exists()) {
    apply(plugin = "com.google.gms.google-services")
    apply(plugin = "com.google.firebase.crashlytics")
}

val localProperties = Properties().apply {
    rootProject.file("local.properties").takeIf { it.exists() }?.inputStream()?.use(::load)
}

/** Machine- or release-specific value from local.properties or -P; none of them are secrets. */
fun setting(name: String, default: String): String =
    localProperties.getProperty(name) ?: providers.gradleProperty(name).getOrElse(default)

/** Google's public sample ids: they always serve test ads and are safe to click. */
val testAdMobAppId = "ca-app-pub-3940256099942544~3347511713"
val testRewardedAdUnitId = "ca-app-pub-3940256099942544/5224354917"

android {
    namespace = "com.chefai.cooking"
    compileSdk {
        version = release(36) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = "com.chefai.cooking"
        minSdk = 26 // Android 8.0+
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        debug {
            // 127.0.0.1 reaches the computer after `adb reverse tcp:8080 tcp:8080` (emulator and phone).
            buildConfigField("String", "BACKEND_URL", "\"${setting("chefai.backendUrl", "http://127.0.0.1:8080/")}\"")
            buildConfigField("String", "REWARDED_AD_UNIT_ID", "\"$testRewardedAdUnitId\"")
            // Simulated purchases until the products exist in Play Console; set to false to use Google Play.
            buildConfigField("boolean", "USE_TEST_STORE", setting("chefai.testStore", "true"))
            manifestPlaceholders["adMobAppId"] = testAdMobAppId
        }
        release {
            buildConfigField("String", "BACKEND_URL", "\"${setting("chefai.releaseBackendUrl", "https://example.invalid/")}\"")
            buildConfigField(
                "String", "REWARDED_AD_UNIT_ID",
                "\"${setting("chefai.rewardedAdUnitId", testRewardedAdUnitId)}\"",
            )
            buildConfigField("boolean", "USE_TEST_STORE", "false")
            manifestPlaceholders["adMobAppId"] = setting("chefai.adMobAppId", testAdMobAppId)

            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.androidx.hilt.lifecycle.viewmodel.compose)
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)
    implementation(libs.okhttp)
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.serialization)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.kotlinx.coroutines.play.services)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
    implementation(libs.androidx.work.runtime)
    implementation(libs.androidx.hilt.work)
    ksp(libs.androidx.hilt.compiler)

    // Monetization
    implementation(libs.billing.ktx)
    implementation(libs.play.services.ads)

    // Identity and Firebase
    implementation(libs.androidx.credentials)
    implementation(libs.androidx.credentials.play.services)
    implementation(libs.googleid)
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.analytics)
    implementation(libs.firebase.auth)
    implementation(libs.firebase.config)
    implementation(libs.firebase.crashlytics)
    implementation(libs.firebase.firestore)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
