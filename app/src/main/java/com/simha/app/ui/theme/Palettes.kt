package com.simha.app.ui.theme

import androidx.compose.ui.graphics.Color

data class Hue(val id: String, val primary: Long, val fill: Long, val onFill: Long, val accent: Long, val darkPrimary: Long, val darkFill: Long, val darkOnFill: Long)

val Hues = listOf(
    Hue("dusk", 0xFF28356B, 0xFFE2E6F8, 0xFF1B2556, 0xFFE8A33D, 0xFFAEB8F0, 0xFF2A3360, 0xFFDDE2FF),
    Hue("ocean", 0xFF1F5A73, 0xFFDCECF2, 0xFF10394A, 0xFFE8A33D, 0xFF9CCFE2, 0xFF1D4050, 0xFFD4EEF7),
    Hue("lotus", 0xFF6B2E5A, 0xFFF3E3EE, 0xFF4A1E3E, 0xFFE39A6B, 0xFFE3AED3, 0xFF4A2442, 0xFFF7DDEF),
    Hue("sand", 0xFF7A4A2E, 0xFFF4E6DA, 0xFF4E2C18, 0xFFD9A441, 0xFFE6BFA3, 0xFF4A3224, 0xFFF6E2D2),
)

fun hueOf(id: String) = Hues.firstOrNull { it.id == id } ?: Hues[0]

fun simhaColors(id: String, dark: Boolean): SimhaColors {
    val h = hueOf(id)
    return if (!dark) LightSimha.copy(
        primary = Color(h.primary), fill = Color(h.fill), onFill = Color(h.onFill), accent = Color(h.accent),
        text = Color(h.onFill).copy(alpha = 1f), snack = Color(h.onFill),
    ) else DarkSimha.copy(
        primary = Color(h.darkPrimary), fill = Color(h.darkFill), onFill = Color(h.darkOnFill), accent = Color(h.accent),
        onPrimary = Color(h.onFill),
    )
}
