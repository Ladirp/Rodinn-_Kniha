import java.util.Base64

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

// Číslo verze dodá GitHub Actions (číslo běhu); při sestavení doma je 1.
val buildNumber = (System.getenv("GITHUB_RUN_NUMBER") ?: "0").toInt()

android {
    namespace = "cz.pridal.kniha"
    compileSdk = 35

    defaultConfig {
        applicationId = "cz.pridal.kniha"
        minSdk = 26
        targetSdk = 35
        versionCode = 100 + buildNumber
        versionName = "1.$buildNumber"
        buildConfigField("String", "REPO", "\"" + (System.getenv("GITHUB_REPOSITORY") ?: "Ladirp/Rodinn-_Kniha") + "\"")
        // Token jen pro zakládání „issues“ s doplněními od rodiny (GitHub Secret DOPLNENI_TOKEN).
        buildConfigField("String", "DOPLNENI_TOKEN", "\"" + (System.getenv("DOPLNENI_TOKEN") ?: "") + "\"")
        ndk { abiFilters += listOf("arm64-v8a") }
    }

    // Stálý podpis z klíče v repozitáři, aby šly aktualizace instalovat přes starší verzi.
    // Volitelně lze přepsat GitHub Secrets SIGNING_*.
    signingConfigs {
        create("kniha") {
            val b64 = System.getenv("SIGNING_KEYSTORE_B64")
            if (!b64.isNullOrBlank()) {
                val f = layout.buildDirectory.file("signing.jks").get().asFile
                f.parentFile.mkdirs(); f.writeBytes(Base64.getDecoder().decode(b64.trim()))
                storeFile = f
                storePassword = System.getenv("SIGNING_STORE_PASSWORD")
                keyAlias = System.getenv("SIGNING_KEY_ALIAS")
                keyPassword = System.getenv("SIGNING_KEY_PASSWORD") ?: System.getenv("SIGNING_STORE_PASSWORD")
            } else {
                storeFile = rootProject.file("keystore/kniha.jks")
                storePassword = "rodinnakniha"
                keyAlias = "kniha"
                keyPassword = "rodinnakniha"
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
            signingConfig = signingConfigs.getByName("kniha")
        }
        debug {
            signingConfig = signingConfigs.getByName("kniha")
        }
    }
    packaging {
        jniLibs { useLegacyPackaging = true }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.12.01")
    implementation(composeBom)
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material:material-icons-core")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")
    implementation("androidx.core:core-ktx:1.15.0")
}
