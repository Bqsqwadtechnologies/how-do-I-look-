import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("io.github.takahirom.roborazzi")
}

val keystoreProps = Properties().apply {
    val f = rootProject.file("keystore.properties")
    if (f.exists()) f.inputStream().use { load(it) }
}
fun cfg(name: String, fallback: String = ""): String =
    ((project.findProperty(name) as String?) ?: System.getenv(name) ?: keystoreProps.getProperty(name))
        ?.takeIf { it.isNotBlank() } ?: fallback

// Google's official AdMob TEST ids. Real ids come from GitHub secrets (see docs/MONETIZATION.md).
val admobApp = cfg("HDIL_ADMOB_APP_ID", "ca-app-pub-3940256099942544~3347511713")
val admobBanner = cfg("HDIL_ADMOB_BANNER_ID", "ca-app-pub-3940256099942544/9214589741")
val admobInterstitial = cfg("HDIL_ADMOB_INTERSTITIAL_ID", "ca-app-pub-3940256099942544/1033173712")
val admobRewarded = cfg("HDIL_ADMOB_REWARDED_ID", "ca-app-pub-3940256099942544/5224354917")
val admobNative = cfg("HDIL_ADMOB_NATIVE_ID", "ca-app-pub-3940256099942544/2247696110")

android {
    namespace = "com.bqsqwad.howdoilook"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.bqsqwad.howdoilook"
        minSdk = 26
        targetSdk = 36
        versionCode = cfg("HDIL_VERSION_CODE").toIntOrNull() ?: 1
        versionName = cfg("HDIL_VERSION_NAME", "1.0.0")
        vectorDrawables { useSupportLibrary = true }
        manifestPlaceholders["admobAppId"] = admobApp
        buildConfigField("String", "ADMOB_BANNER", "\"$admobBanner\"")
        buildConfigField("String", "ADMOB_INTERSTITIAL", "\"$admobInterstitial\"")
        buildConfigField("String", "ADMOB_REWARDED", "\"$admobRewarded\"")
        buildConfigField("String", "ADMOB_NATIVE", "\"$admobNative\"")
    }

    flavorDimensions += "store"
    productFlavors {
        create("google") {
            dimension = "store"
            buildConfigField("String", "STORE_NAME", "\"Google Play\"")
            buildConfigField("String", "STORE_URL", "\"https://play.google.com/store/apps/details?id=com.bqsqwad.howdoilook\"")
        }
        create("amazon") {
            dimension = "store"
            buildConfigField("String", "STORE_NAME", "\"Amazon Appstore\"")
            // Fire devices are ARM; dropping x86 halves the universal APK size.
            ndk { abiFilters += listOf("arm64-v8a", "armeabi-v7a") }
            buildConfigField("String", "STORE_URL", "\"https://www.amazon.com/gp/mas/dl/android?p=com.bqsqwad.howdoilook\"")
        }
    }

    signingConfigs {
        create("release") {
            val path = cfg("HDIL_KEYSTORE_PATH")
            if (path.isNotEmpty()) {
                storeFile = file(path)
                storePassword = cfg("HDIL_KEYSTORE_PASSWORD")
                keyAlias = cfg("HDIL_KEY_ALIAS")
                keyPassword = cfg("HDIL_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            if (cfg("HDIL_KEYSTORE_PATH").isNotEmpty()) signingConfig = signingConfigs.getByName("release")
        }
        debug { applicationIdSuffix = ".debug" }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    buildFeatures { compose = true; buildConfig = true }
    testOptions { unitTests { isIncludeAndroidResources = true } }
    packaging { resources { excludes += "/META-INF/{AL2.0,LGPL2.1}" } }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.09.02")
    implementation(composeBom)
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.core:core-splashscreen:1.0.1")
    implementation("androidx.activity:activity-compose:1.9.2")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.6")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.6")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.6")
    implementation("androidx.lifecycle:lifecycle-process:2.8.6")
    implementation("androidx.navigation:navigation-compose:2.8.2")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.datastore:datastore-preferences:1.1.1")
    implementation("androidx.work:work-runtime-ktx:2.9.1")
    implementation("androidx.exifinterface:exifinterface:1.3.7")
    implementation("io.coil-kt:coil-compose:2.7.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.8.1")
    // On-device photo analysis (nothing is uploaded)
    implementation("com.google.mlkit:face-detection:16.1.7")
    implementation("com.google.mlkit:image-labeling:17.0.9")
    // Ads + consent
    implementation("com.google.android.gms:play-services-ads:23.6.0")
    implementation("com.google.android.ump:user-messaging-platform:3.1.0")
    // Store billing
    "googleImplementation"("com.android.billingclient:billing-ktx:8.0.0")
    "amazonImplementation"("com.amazon.device:amazon-appstore-sdk:3.0.9")

    debugImplementation("androidx.compose.ui:ui-tooling")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.13")
    testImplementation("io.github.takahirom.roborazzi:roborazzi:1.32.2")
    testImplementation("io.github.takahirom.roborazzi:roborazzi-compose:1.32.2")
    testImplementation("androidx.compose.ui:ui-test-junit4")
    testImplementation("androidx.test:core:1.6.1")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}
