package com.example.design.ui.theme

import androidx.compose.ui.graphics.Color

object AppColors {

    // 🌙 Dark theme colors
    val primary = Color(0xFF06C167)        // Uber Eats green
    val onPrimary = Color(0xFFFFFFFF)      // Text on green
    val secondary = Color(0xFF04A458)      // Darker green
    val background = Color(0xFF121212)     // App background
    val surface = Color(0xFF1C1C1E)        // Card / bottom sheets
    val onBackground = Color(0xFFFFFFFF)   // Main text
    val onSurface = Color(0xFFA0A0A0)      // Secondary text
    val error = Color(0xFFFF3B30)          // Error red

    // ☀️ Light theme colors (true opposite)
    val primaryLight = Color(0xFF06C167)        // Same Uber green for brand consistency
    val onPrimaryLight = Color(0xFFFFFFFF)      // Text on green button
    val secondaryLight = Color(0xFF04A458)
    val backgroundLight = Color(0xFFFFFFFF)     // White app background
    val onBackgroundLight = Color(0xFF121212)   // Black text (opposite of dark theme)

    val surfaceLight = Color(0xFFF9F9F9)        // Light gray cards
    val onSurfaceLight = Color(0xFF2C2C2C)      // Dark gray text on card
    val errorLight = Color(0xFFFF3B30)          // Same red for consistency
}