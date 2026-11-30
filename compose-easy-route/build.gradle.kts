import org.jetbrains.kotlin.gradle.dsl.KotlinVersion

plugins {
    id(Dependencies.Plugins.androidLibrary)
    id(Dependencies.Plugins.composeCompilerPlugin)
}

android {
    compileSdk = Config.compileSdk

    defaultConfig {
        namespace = "com.lanars.compose_easy_route"
        minSdk = Config.minSdk

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        consumerProguardFiles("consumer-rules.pro")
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

    publishing {
        publishing {
            singleVariant("release")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
    }
}

kotlin {
    coreLibrariesVersion = Config.kotlinCoreLibrariesVersion
    compilerOptions {
        apiVersion.set(KotlinVersion.fromVersion(Config.kotlinLanguageVersion))
        languageVersion.set(KotlinVersion.fromVersion(Config.kotlinLanguageVersion))
    }
}

dependencies {
    api(project(":compose-easy-route-core"))

    api(Dependencies.Compose.navigation)

    testImplementation(Dependencies.Test.junit)
    androidTestImplementation(Dependencies.Test.androidExtJunit)
    androidTestImplementation(Dependencies.Test.androidEspresso)
}