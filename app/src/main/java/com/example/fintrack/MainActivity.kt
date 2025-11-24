package com.example.fintrack // <-- PASTIKAN INI SAMA DI SEMUA FILE

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import com.example.fintrack.FinTrackApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            // Mengatur tema warna aplikasi (Biru)
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = Color(0xFF2563EB), // Blue 600
                    secondary = Color(0xFF4F46E5), // Indigo 600
                    background = Color(0xFFF9FAFB) // Gray 50
                )
            ) {
                // Memanggil layar utama aplikasi
                // Jika tulisan di bawah ini Merah:
                // 1. Cek apakah file FinTrackApp.kt sudah dibuat?
                // 2. Cek apakah "package ..." di atas sama dengan file FinTrackApp.kt?
                FinTrackApp()
            }
        }
    }
}