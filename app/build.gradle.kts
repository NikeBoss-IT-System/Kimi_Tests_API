plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

val aiStoreFile = providers.gradleProperty("aiKeyShell.storeFile").orNull
val aiStorePassword = providers.gradleProperty("aiKeyShell.storePassword").orNull
val aiKeyAlias = providers.gradleProperty("aiKeyShell.keyAlias").orNull
val aiKeyPassword = providers.gradleProperty("aiKeyShell.keyPassword").orNull
val hasReleaseKeystore = !aiStoreFile.isNullOrBlank()

android {
    namespace = "dev.bloger.aikeyshell"
    compileSdk = 35

    defaultConfig {
        applicationId = "dev.bloger.aikeyshell"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0.0"
    }

    signingConfigs {
        if (hasReleaseKeystore) {
            create("release") {
                storeFile = file(aiStoreFile)
                storePassword = aiStorePassword
                keyAlias = aiKeyAlias
                keyPassword = aiKeyPassword
            }
        }
    }

    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
        }

        release {
            isMinifyEnabled = false
            isShrinkResources = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )

            // Главное: без твоего keystore release подписывается debug-ключом,
            // поэтому APK сразу ставится на телефон.
            signingConfig = if (hasReleaseKeystore) {
                signingConfigs.getByName("release")
            } else {
                signingConfigs.getByName("debug")
            }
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
}

dependencies {
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.android.material:material:1.12.0")
    implementation("androidx.constraintlayout:constraintlayout:2.2.0")
    implementation("androidx.security:security-crypto:1.1.0-alpha06")
}
