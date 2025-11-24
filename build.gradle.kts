// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    // Kita gunakan definisi manual (id & version) agar versi Kotlin selaras dengan Module App
    id("com.android.application") version "8.2.0" apply false
    id("com.android.library") version "8.2.0" apply false

    // Kita paksakan menggunakan Kotlin 2.0.0 agar sesuai dengan plugin Compose
    id("org.jetbrains.kotlin.android") version "2.0.0" apply false

    // INI YANG SEBELUMNYA HILANG: Mendaftarkan Plugin Compose Compiler
    id("org.jetbrains.kotlin.plugin.compose") version "2.0.0" apply false
}