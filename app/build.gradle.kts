plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    // keep compose plugin if you still use it elsewhere
    alias(libs.plugins.kotlin.compose)
    id("com.google.gms.google-services") // ✅ Firebase plugin
}

android {
    namespace = "com.fake.prog7314_ice_task_1"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.fake.prog7314_ice_task_1"
        minSdk = 24
        targetSdk = 35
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

    kotlinOptions {
        jvmTarget = "17"
    }

    // You can keep compose true for other screens, but our Snake game uses a normal View
    buildFeatures {
        compose = true
        viewBinding = true   // ✅ enable for activity_main.xml etc.
    }
}

dependencies {
    // ----- existing Compose & AndroidX dependencies -----
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)

    // ----- ✅ Firebase dependencies -----
    implementation(platform("com.google.firebase:firebase-bom:33.3.0")) // Use latest Firebase BOM
    implementation("com.google.firebase:firebase-auth-ktx")
    implementation("com.google.firebase:firebase-firestore-ktx")

    // ----- ✅ Extra Android libraries you’ll need -----
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.android.material:material:1.12.0")
    implementation("androidx.constraintlayout:constraintlayout:2.2.0")
}
