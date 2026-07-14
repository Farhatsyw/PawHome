package com.example.pawhome.ui.theme

import androidx.compose.ui.graphics.Color

// Base neumorphism surface
val CreamBase       = Color(0xFFFFF2DB) // background
val PeachSurface    = Color(0xFFFFE5BF) // surface / card
val AccentRed       = Color(0xFFF62440) // primary action / alert
val AccentRedDark   = Color(0xFFC81730) // pressed state red
val AccentRedSoft   = Color(0xFFFFD9DE) // light red bg (badge/chip)

// Neumorphic shadow pair (diturunkan dari CreamBase/PeachSurface)
val ShadowLight     = Color(0xFFFFFFFF) // highlight (cahaya)
val ShadowDark      = Color(0xFFE8D5B5) // bayangan (gelap dari base)
val ShadowDarkStrong= Color(0xFFD8C09E) // untuk pressed/concave state

// Text
val TextPrimary     = Color(0xFF3B2F2F) // coklat gelap hangat, bukan hitam pekat
val TextSecondary   = Color(0xFF8A7A66)
val TextOnRed       = Color(0xFFFFFFFF)

// Status (tetap dalam nuansa hangat agar tidak clash)
val SuccessGreen    = Color(0xFF3CB878)
val WarningAmber    = Color(0xFFF6A623)
val InfoBlue        = Color(0xFF4FA3D1)
val DangerRed       = AccentRed

// Mappings of old colors for backward compatibility
val PrimaryPurple   = AccentRed
val DeepPurple      = AccentRedDark
val SecondaryPurple = AccentRedSoft
val LightPurple     = AccentRedSoft
val BackgroundWhite = CreamBase
val CardBackground  = PeachSurface
val BorderColor     = ShadowDark
val SurfaceLight    = CreamBase
val WarningOrange   = WarningAmber

val GradientStart   = AccentRed
val GradientEnd     = AccentRedDark
val ChipLavender    = AccentRedSoft

val NeonPink        = AccentRed
val NeonBlue        = InfoBlue
val NeonCyan        = InfoBlue
val SoftPeach       = CreamBase
val GlassWhite      = Color(0x99FFF2DB)
val CardShadow      = Color(0x1AE8D5B5)
