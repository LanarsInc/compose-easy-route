import org.jetbrains.kotlin.gradle.dsl.KotlinVersion

plugins {
    id(Dependencies.Plugins.javaLibrary)
    id(Dependencies.Plugins.kotlinJvm)
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    jvmToolchain(17)
    coreLibrariesVersion = Config.kotlinCoreLibrariesVersion
    compilerOptions {
        apiVersion.set(KotlinVersion.fromVersion(Config.kotlinLanguageVersion))
        languageVersion.set(KotlinVersion.fromVersion(Config.kotlinLanguageVersion))
    }
}

dependencies {
    implementation(project(":compose-easy-route-core"))

    implementation(Dependencies.CodeGen.ksp)
    implementation(Dependencies.CodeGen.kotlinPoet)
    implementation(Dependencies.CodeGen.kotlinPoetKsp)
}