plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.devtools.ksp")
}

android {
    namespace = "com.example.studyplanner"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.studyplanner"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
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

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
    }
}

dependencies {

    // --- Android + Compose basics (from the Compose fundamentals deck) ---
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.activity:activity-compose:1.9.3")

    // The BOM fixes one consistent set of Compose versions, so the Compose
    // lines below carry no version number of their own.
    implementation(platform("androidx.compose:compose-bom:2024.10.01"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")

    // --- ViewModel in Compose + collectAsStateWithLifecycle ---
    // (ViewModel/MVVM deck and Storage and persistence deck)
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")

    // --- Navigation Compose: NavHost, routes, back stack (Navigation Compose deck) ---
    // The deck's live build uses 2.10.2. That version needs Kotlin 2.1 and
    // Compose 1.10, newer than this project's Kotlin 2.0.21 and Compose BOM
    // 2024.10.01. 2.8.9 is built for the same Compose version as our BOM and
    // has the same functions the deck uses (rememberNavController, NavHost,
    // composable, navigate, popBackStack).
    implementation("androidx.navigation:navigation-compose:2.8.9")

    // --- Retrofit + Gson: talking to a web API (Network data with Retrofit deck) ---
    // Retrofit turns an interface with @GET into a real HTTP request. The
    // converter reads the JSON reply into Kotlin data classes. The Retrofit
    // deck shows the kotlinx converter, which needs an extra Gradle plugin;
    // Gson needs none and is taught in the Network Requests deck
    // (@SerializedName), so it is the one used here.
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")

    // --- WorkManager: work that must run even when the app is closed ---
    // The ViewModel deck (slide "A coroutine belongs to an owner") names
    // WorkManager as the owner of work that "should outlive a screen". It is
    // used for the deadline reminder notification (feature 5).
    implementation("androidx.work:work-runtime-ktx:2.9.1")

    // --- Room: the local database (Storage and persistence deck) ---
    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    ksp("androidx.room:room-compiler:2.6.1")

    // --- Tooling: makes @Preview work inside Android Studio ---
    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation(platform("androidx.compose:compose-bom:2024.10.01"))
}
