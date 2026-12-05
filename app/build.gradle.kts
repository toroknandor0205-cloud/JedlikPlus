import java.util.Base64

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
}

// Decode committed keystore before Android signingConfigs evaluate
val jedlikKeystoreFile = rootProject.file("keystore/jedlik-debug.jks")
val jedlikKeystoreB64 = rootProject.file("keystore/jedlik-debug.b64")
if (!jedlikKeystoreFile.exists()) {
    check(jedlikKeystoreB64.exists()) {
        "Missing keystore/jedlik-debug.b64 — required for Google Sign-In SHA-1"
    }
    jedlikKeystoreFile.parentFile.mkdirs()
    jedlikKeystoreFile.writeBytes(Base64.getDecoder().decode(jedlikKeystoreB64.readText().trim()))
    println("Decoded jedlik-debug.jks (${jedlikKeystoreFile.length()} bytes)")
}
check(jedlikKeystoreFile.exists() && jedlikKeystoreFile.length() > 0) {
    "Jedlik keystore missing after decode"
}

android {
    namespace = "com.jedlik.plus"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.jedlik.plus"
        minSdk = 26
        targetSdk = 35
        versionCode = 6
        versionName = "1.4.1"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        create("jedlikDebug") {
            storeFile = jedlikKeystoreFile
            storePassword = "jedlikplus"
            keyAlias = "jedlikdebug"
            keyPassword = "jedlikplus"
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = signingConfigs.getByName("jedlikDebug")
        }
        debug {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("jedlikDebug")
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

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material.icons.extended)
    implementation(libs.androidx.navigation.compose)

    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    implementation(libs.androidx.datastore.preferences)
    implementation(libs.zxing.core)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.okhttp)
    implementation(libs.play.services.auth)

    debugImplementation(libs.androidx.ui.tooling)
}
