object Dependencies {
    object Android {
        const val coreKtx = "androidx.core:core-ktx:1.19.0"
    }

    object Compose {
        const val composeVersion = "1.12.0"

        const val ui = "androidx.compose.ui:ui:$composeVersion"
        const val material = "androidx.compose.material:material:$composeVersion"
        const val preview = "androidx.compose.ui:ui-tooling-preview:$composeVersion"
        const val activityCompose = "androidx.activity:activity-compose:1.13.0"
        const val navigation = "androidx.navigation:navigation-compose:2.9.8"

        // androidx.compose.material:material-icons-core / -extended were deprecated in Compose
        // Material 1.7 and are NO LONGER PUBLISHED: 1.7.8 is the final release, and
        // androidx.compose.material:material stopped depending on material-icons-core.
        // The artifact is API-frozen but still resolves and stays binary compatible with newer
        // Compose, so it is pinned here deliberately. Replace with vector drawables (Material
        // Symbols) if the pin ever stops resolving.
        const val materialIcons = "androidx.compose.material:material-icons-extended:1.7.8"

        const val uiTooling = "androidx.compose.ui:ui-tooling:$composeVersion"
        const val uiTestManifest = "androidx.compose.ui:ui-test-manifest:$composeVersion"

        const val junit = "androidx.compose.ui:ui-test-junit4:$composeVersion"
    }

    object Lifecycle {
        private const val version = "2.11.0"
        const val lifecycleKtx = "androidx.lifecycle:lifecycle-runtime-ktx:$version"
    }

    object Hilt {
        const val version = "2.60.1"
        const val hiltAndroid = "com.google.dagger:hilt-android:$version"
        const val hiltAndroidCompiler = "com.google.dagger:hilt-android-compiler:$version"
        const val hiltCompiler = "com.google.dagger:hilt-compiler:$version"
        const val navigationCompose = "androidx.hilt:hilt-navigation-compose:1.4.0"
    }

    object CodeGen {
        const val ksp = "com.google.devtools.ksp:symbol-processing-api:${Plugins.kspVersion}"

        const val kotlinPoetVersion = "2.3.0"
        const val kotlinPoet = "com.squareup:kotlinpoet:$kotlinPoetVersion"
        const val kotlinPoetKsp = "com.squareup:kotlinpoet-ksp:$kotlinPoetVersion"
    }

    object Plugins {
        const val androidApplication = "com.android.application"
        const val androidApplicationVersion = "9.3.1"

        const val androidLibrary = "com.android.library"
        const val androidLibraryVersion = "9.3.1"

        const val kotlinVersion = "2.4.10"

        const val ksp = "com.google.devtools.ksp"

        // Since 2.3.0 KSP versions independently of Kotlin (no more <kotlin>-<ksp> suffix).
        const val kspVersion = "2.3.11"

        // AGP 9 has built-in Kotlin support and pins KGP/KSP to the versions it ships with
        // (KGP 2.2.10 / KSP 2.2.10-2.0.2). Putting newer ones on the root buildscript classpath
        // is the supported way to override that.
        const val kotlinGradlePlugin =
            "org.jetbrains.kotlin:kotlin-gradle-plugin:$kotlinVersion"
        const val kspGradlePlugin =
            "com.google.devtools.ksp:symbol-processing-gradle-plugin:$kspVersion"

        const val javaLibrary = "java-library"

        const val kotlinJvm = "org.jetbrains.kotlin.jvm"

        const val kotlinParcelize = "kotlin-parcelize"

        const val hiltAndroid = "dagger.hilt.android.plugin"

        const val hiltAndroidGradlePlugin =
            "com.google.dagger:hilt-android-gradle-plugin:${Hilt.version}"

        const val mavenPublish = "maven-publish"

        const val composeCompilerPlugin = "org.jetbrains.kotlin.plugin.compose"
    }

    object Test {
        const val junit = "junit:junit:4.13.2"
        const val androidExtJunit = "androidx.test.ext:junit:1.3.0"
        const val androidEspresso = "androidx.test.espresso:espresso-core:3.7.0"
    }
}