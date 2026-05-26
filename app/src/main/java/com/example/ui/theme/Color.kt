package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Professional Polish Light Theme Colors
val M3Primary = Color(0xFF6750A4)
val M3Secondary = Color(0xFF625B71)
val M3Background = Color(0xFFFEF7FF)
val M3Surface = Color(0xFFF3EDF7)
val M3SurfaceVariant = Color(0xFFECE6F0)
val M3OnPrimary = Color(0xFFFFFFFF)
val M3OnBackground = Color(0xFF1D1B20)
val M3OnSurface = Color(0xFF1D1B20)
val M3OnSurfaceVariant = Color(0xFF49454F)

val M3PrimaryContainer = Color(0xFFEADDFF)
val M3OnPrimaryContainer = Color(0xFF21005D)
val M3SecondaryContainer = Color(0xFFE8DEF8)
val M3Border = Color(0xFFCAC4D0)

// Premium Slate Dark Colors (for professional, elegant low-light mode)
val SlateDarkBg = Color(0xFF121B22)
val SlateDarkSurface = Color(0xFF1F2C34)
val SlateDarkPrimary = Color(0xFFD0BCFF) // coordinates nicely with primary
val SlateDarkSecondary = Color(0xFF2A3942)

// Chat Bubbles (coordinates with Professional Polish theme)
val BubbleMeLight = Color(0xFFEADDFF) // Beautiful light purple for user bubble
val BubbleOtherLight = Color(0xFFFFFFFF)
val BubbleMeDark = Color(0xFF6750A4) // solid primary purple in dark mode
val BubbleOtherDark = Color(0xFF1F2C34)

val StatusGreen = Color(0xFF4CAF50)
val StatusAway = Color(0xFFFFB300)
val TextSecondary = Color(0xFF49454F)
val BorderLight = Color(0xFFCAC4D0)

// Unified M3 Avatar Color Palettes
data class CustomAvatarColor(val bg: Color, val text: Color)

val AvatarColorsList = listOf(
    CustomAvatarColor(Color(0xFF6750A4), Color(0xFFFFFFFF)), // M3 Violet
    CustomAvatarColor(Color(0xFF0061A4), Color(0xFFFFFFFF)), // M3 Blue
    CustomAvatarColor(Color(0xFFD8E2FF), Color(0xFF001D47)), // Navy Light Pair
    CustomAvatarColor(Color(0xFFEADDFF), Color(0xFF21005D)), // Lavender Light Pair
    CustomAvatarColor(Color(0xFFE2F0D9), Color(0xFF2D5E1E)), // Light Sage Pair
    CustomAvatarColor(Color(0xFFFFF0E0), Color(0xFF8D5B00))  // Soft Peach Pair
)



