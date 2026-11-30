package com.simha.app.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

@Immutable
data class SimhaColors(
    val page: Color,
    val surface: Color,
    val fill: Color,
    val border: Color,
    val text: Color,
    val text2: Color,
    val primary: Color,
    val onPrimary: Color,
    val accent: Color,
    val success: Color,
    val emergency: Color,
    val onEmergency: Color,
    val onSuccess: Color,
    val surface2: Color,
    val onFill: Color,
    val goldContainer: Color,
    val onGold: Color,
    val onGoldContainer: Color,
    val okContainer: Color,
    val dangerContainer: Color,
    val snack: Color,
    val onSnack: Color,
)

val LightSimha = SimhaColors(
    page = Color(0xFFFAF7F2), surface = Color(0xFFFFFFFF), fill = Color(0xFFE2E6F8), border = Color(0xFFE9E2D6),
    text = Color(0xFF1B2040), text2 = Color(0xFF5D6175), primary = Color(0xFF28356B), onPrimary = Color.White,
    accent = Color(0xFFE8A33D), success = Color(0xFF3A7680), emergency = Color(0xFFC4584A),
    onEmergency = Color.White, onSuccess = Color.White,
    surface2 = Color(0xFFF2EDE5), onFill = Color(0xFF1B2556), goldContainer = Color(0xFFFCEBD0), onGold = Color(0xFF3A2408),
    onGoldContainer = Color(0xFF9A5B07), okContainer = Color(0xFFE0EEF0), dangerContainer = Color(0xFFFBEAE5),
    snack = Color(0xFF1B2040), onSnack = Color.White,
)

val DarkSimha = SimhaColors(
    page = Color(0xFF0F1018), surface = Color(0xFF181A26), fill = Color(0xFF2A3360), border = Color(0xFF2A2D3D),
    text = Color(0xFFEEEDF5), text2 = Color(0xFFA6A7BA), primary = Color(0xFFAEB8F0), onPrimary = Color(0xFF141B44),
    accent = Color(0xFFEDB257), success = Color(0xFF8CC6CF), emergency = Color(0xFFD0685B),
    onEmergency = Color(0xFF2B0B07), onSuccess = Color(0xFF0E2A2F),
    surface2 = Color(0xFF212433), onFill = Color(0xFFDDE2FF), goldContainer = Color(0xFF3A2E1A), onGold = Color(0xFF3A2408),
    onGoldContainer = Color(0xFFF7C870), okContainer = Color(0xFF1C3236), dangerContainer = Color(0xFF3E2522),
    snack = Color(0xFFEEEDF5), onSnack = Color(0xFF1B2040),
)
