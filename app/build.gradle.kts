@file:Suppress("DEPRECATION")

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
    alias(libs.plugins.google.services)

    alias(libs.plugins.google.firebase.crashlytics)
    alias(libs.plugins.google.firebase.perf)

}

android {
    namespace = "com.cuso.tailor"

    compileSdk = 37

    packaging {
        resources {
            excludes += setOf(
                "META-INF/LICENSE*",
                "META-INF/NOTICE*",
                "META-INF/AL2.0",
                "META-INF/LGPL2.1"
            )
        }
    }

    defaultConfig {
        applicationId = "com.cuso.tailor"
        minSdk = 25
        //noinspection OldTargetApi
        targetSdk = 36

        //VERSION
        versionCode = 3
        versionName = "1.0.2"

        buildConfigField("long", "CLOUD_PROJECT_NUMBER", "123456789012L")
    }


    buildTypes {

        debug {
            isDebuggable = true
            isMinifyEnabled = false
            configure<com.google.firebase.perf.plugin.FirebasePerfExtension> {
                setInstrumentationEnabled(false)
            }

            buildConfigField(
                "String",
                "BASE_URL",
                "\"http://192.168.88.20:5000/\""
            )
        }

        release {
            isDebuggable = false
            isMinifyEnabled = true
            isShrinkResources = true

            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )

            buildConfigField(
                "String",
                "BASE_URL",
                "\"https://tailorapi.cusotechnologies.com/\""
            )
        }

        // Local fast-startup test variant (R8 minified, no debug/studio agents, local BASE_URL)
        create("fastLocal") {
            initWith(getByName("release"))
            signingConfig = signingConfigs.getByName("debug")
            matchingFallbacks += listOf("release")

            buildConfigField(
                "String",
                "BASE_URL",
                "\"http://192.168.88.4:5000/\""
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    //noinspection WrongGradleMethod
    kotlin {
        compilerOptions {
            jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_11)
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    // Compose BOM
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.appcompat)

    implementation(libs.androidx.compose.animation)
    implementation(libs.androidx.compose.foundation.layout)
    implementation(libs.androidx.compose.material)
    lintChecks(libs.androidx.compose.material3.lint)
    implementation(libs.androidx.compose.runtime)
    implementation(libs.androidx.compose.runtime.livedata)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.text)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.ui.unit)

    // Core
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)

    // Navigation
    implementation(libs.androidx.navigation.compose)

    // Splash & ART Baseline Profile Installer
    implementation(libs.androidx.core.splashscreen)
    implementation("androidx.profileinstaller:profileinstaller:1.4.1")
    implementation(libs.androidx.room3.common.jvm)
    implementation(libs.litert.api)

    // Google Auth
    //noinspection LoginCredentials
    implementation(libs.play.services.auth)
    //noinspection LoginCredentials
    implementation(libs.androidx.credentials.core)
    //noinspection LoginCredentials
    implementation(libs.androidx.credentials.play.services)
    //noinspection LoginCredentials
    implementation(libs.googleid)

    implementation(libs.firebase.ai)

    // Coroutines
    implementation(libs.kotlinx.coroutines.android)

    // Room
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    implementation(libs.volley)
    ksp(libs.room.compiler)

    // Hilt
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.androidx.hilt.navigation.compose)

    // Firebase
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.firestore)
    implementation(libs.firebase.auth)

    // Icons
    implementation(libs.androidx.compose.material.icons.extended)

    // Gson
    implementation(libs.gson)

    // Retrofit + OkHttp
    implementation(libs.retrofit)
    implementation(libs.converter.gson)
    implementation(libs.logging.interceptor)

    // Phone validation
    implementation(libs.libphonenumber)

    // Coil
    implementation(libs.coil.compose)

    // Charts
    implementation(libs.vico.compose)
    implementation(libs.vico.compose.m3)

    // Unit tests
    testImplementation(libs.junit)

    // Instrumented tests
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.runner)
    androidTestImplementation(libs.androidx.espresso.core)
    implementation(libs.accompanist.permissions)
    implementation(libs.colorpicker.compose)

    // iText7 for PDF generation
//    implementation(libs.itext.kernel)
//    implementation(libs.itext.io)
//    implementation(libs.itext.layout)


    // For printing
    implementation(libs.androidx.print)

    //CRASHLYTICS
    implementation(libs.firebase.crashlytics)
    implementation(libs.firebase.analytics)

    //PERFORMANCE
    implementation(libs.firebase.perf)

    //UCrop for ProfileImageCrop
    implementation(libs.ucrop)
    implementation(libs.androidx.transition)

    //window app size class
    implementation (libs.androidx.compose.material3.window.size.class1)

    //QR barcode
    implementation(libs.core)

    // Meta App Events SDK
    implementation(libs.facebook.core)

    //SOCKET
    implementation("io.socket:socket.io-client:2.1.0") {
        exclude(group = "org.json", module = "json")
    }

    //chrome tab
    implementation(libs.androidx.browser)

    //FCM
    implementation(libs.firebase.messaging)

    //Force Update push
    implementation(libs.app.update)
    implementation(libs.app.update.ktx)

    //Google Play Integrity
    implementation(libs.play.integrity)

    //Room DB Encryption
    implementation(libs.sqlcipher.android)
    implementation(libs.androidx.sqlite.ktx)

    // Google ML Kit Barcode Scanning
    //noinspection UseTomlInstead
    implementation("com.google.mlkit:barcode-scanning:17.3.0")

}