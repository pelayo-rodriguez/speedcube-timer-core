import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.plugin.mpp.apple.XCFramework
import org.jetbrains.kotlin.gradle.targets.native.tasks.KotlinNativeTest

plugins {
    kotlin("multiplatform") version "2.5.0"
    kotlin("plugin.serialization") version "2.5.0"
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

    val xcf = XCFramework("SpeedCubeTimerCore")
    listOf(iosArm64(), iosSimulatorArm64()).forEach {
        it.binaries.framework {
            baseName = "SpeedCubeTimerCore"
            xcf.add(this)
        }
    }

    sourceSets {
        commonTest.dependencies {
            implementation(kotlin("test"))
            implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.13.0")
        }
    }
}

val cases = layout.projectDirectory.dir("cases")
val casesDir = cases.asFile.absolutePath

tasks.withType<Test>().configureEach {
    inputs.dir(cases).withPathSensitivity(PathSensitivity.RELATIVE)
    systemProperty("cases.dir", casesDir)
}

tasks.withType<KotlinNativeTest>().configureEach {
    inputs.dir(cases).withPathSensitivity(PathSensitivity.RELATIVE)
    // simctl passes variables prefixed with SIMCTL_CHILD_ to the simulator
    environment("SIMCTL_CHILD_CASES_DIR", casesDir)
    environment("CASES_DIR", casesDir)
}
