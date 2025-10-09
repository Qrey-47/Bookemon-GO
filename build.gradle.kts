// Top-level build.gradle.kts
buildscript {
    dependencies {
        classpath("com.android.tools.build:gradle:8.11.2")
        classpath(kotlin("gradle-plugin", version = "1.9.0"))
    }
}

// Top-level build.gradle.kts
plugins {
    // Keep Kotlin DSL
    kotlin("jvm") version "1.9.20" apply false
    id("com.android.application") version "8.6.0" apply false
    id("org.jetbrains.kotlin.android") version "1.9.20" apply false
}

tasks.register("clean", Delete::class) {
    delete(rootProject.buildDir)
}


allprojects {
}
