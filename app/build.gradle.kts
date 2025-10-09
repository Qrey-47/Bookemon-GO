plugins {
    id("com.android.application")
    kotlin("android")
}

android {
    namespace = "com.example.bookemon_go"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.example.bookemon_go"
        minSdk = 24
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
        debug {
            isMinifyEnabled = false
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
        viewBinding = true
    }

    lint {
        abortOnError = false // Allows build even with Lint false positives like ArFragment
    }

    packaging {
        // Required to avoid native lib 16 KB issues on APK (safe for App Bundle)
        jniLibs {
            useLegacyPackaging = false
        }
    }
}

dependencies {
    // Kotlin + AndroidX
    implementation("androidx.core:core-ktx:1.13.0")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.android.material:material:1.11.0")
    implementation("androidx.constraintlayout:constraintlayout:2.2.0")

    // Sceneform maintained fork (16 KB compliant)
    implementation("com.gorisse.thomas.sceneform:sceneform:1.23.0")

    // ARCore
    implementation("com.google.ar:core:1.49.0")

    // Testing
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
}
