plugins {
    id(Dependencies.Plugins.androidApplication)
    id(Dependencies.Plugins.ksp)
    id(Dependencies.Plugins.kotlinParcelize)
    id(Dependencies.Plugins.hiltAndroid)
    id(Dependencies.Plugins.composeCompilerPlugin)
}

android {
    compileSdk = Config.compileSdk

    defaultConfig {
        namespace = "com.lanars.compose_easy_route.sample"
        applicationId = "com.lanars.compose_easy_route.sample"
        minSdk = Config.minSdk
        targetSdk = Config.targetSdk
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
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
    implementation(project(":compose-easy-route"))
    ksp(project(":compose-easy-route-generator"))

    implementation(Dependencies.Compose.ui)
    implementation(Dependencies.Compose.material)
    implementation(Dependencies.Compose.materialIcons)
    implementation(Dependencies.Compose.activityCompose)
    debugImplementation(Dependencies.Compose.preview)
    debugImplementation(Dependencies.Compose.uiTooling)
    debugImplementation(Dependencies.Compose.uiTestManifest)

    implementation(Dependencies.Android.coreKtx)
    implementation(Dependencies.Lifecycle.lifecycleKtx)

    implementation(Dependencies.Hilt.hiltAndroid)
    ksp(Dependencies.Hilt.hiltCompiler)
    ksp(Dependencies.Hilt.hiltAndroidCompiler)
    implementation(Dependencies.Hilt.lifecycleViewModelCompose)

    testImplementation(Dependencies.Test.junit)
    androidTestImplementation(Dependencies.Test.androidExtJunit)
    androidTestImplementation(Dependencies.Test.androidEspresso)
    androidTestImplementation(Dependencies.Compose.junit)
}