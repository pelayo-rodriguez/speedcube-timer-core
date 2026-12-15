import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    kotlin("multiplatform") version "2.5.0"
}

group = "com.projects.pelayo"
version = "1.0.0"

repositories {
    mavenCentral()
}

kotlin {
    jvmToolchain(27)

    jvm {
        // The Android app targets Java 17
        compilerOptions.jvmTarget = JvmTarget.JVM_17
    }

    iosArm64()
    iosSimulatorArm64()

    sourceSets {
        commonTest.dependencies {
            implementation(kotlin("test"))
        }
    }
}