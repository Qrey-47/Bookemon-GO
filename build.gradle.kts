// Top-level build.gradle.kts
buildscript {
    dependencies {
        classpath("com.android.tools.build:gradle:8.2.1")
        classpath(kotlin("gradle-plugin", version = "1.9.0"))
    }
}

plugins {
    id("com.android.application") version "8.2.1" apply false
    kotlin("android") version "1.9.0" apply false
}

allprojects {
    repositories {
        google()
        mavenCentral()
    }
}
