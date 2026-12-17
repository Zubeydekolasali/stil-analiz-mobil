package com.example.stilanaliz.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Başlıklar zarif tırnaklı (serif), metinler sade yazı tipi
val BaslikFontu = FontFamily.Serif
val MetinFontu = FontFamily.SansSerif

val Typography = Typography(
    displaySmall = TextStyle(fontFamily = BaslikFontu, fontWeight = FontWeight.Normal, fontSize = 34.sp, letterSpacing = 1.sp),
    headlineLarge = TextStyle(fontFamily = BaslikFontu, fontWeight = FontWeight.Normal, fontSize = 30.sp, letterSpacing = 0.5.sp),
    headlineMedium = TextStyle(fontFamily = BaslikFontu, fontWeight = FontWeight.Normal, fontSize = 26.sp, letterSpacing = 0.5.sp),
    headlineSmall = TextStyle(fontFamily = BaslikFontu, fontWeight = FontWeight.Normal, fontSize = 22.sp),
    titleLarge = TextStyle(fontFamily = BaslikFontu, fontWeight = FontWeight.Medium, fontSize = 20.sp),
    titleMedium = TextStyle(fontFamily = MetinFontu, fontWeight = FontWeight.Medium, fontSize = 16.sp, letterSpacing = 0.15.sp),
    bodyLarge = TextStyle(fontFamily = MetinFontu, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontFamily = MetinFontu, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp),
    bodySmall = TextStyle(fontFamily = MetinFontu, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.3.sp),
    labelLarge = TextStyle(fontFamily = MetinFontu, fontWeight = FontWeight.Medium, fontSize = 14.sp, letterSpacing = 1.sp),
    labelSmall = TextStyle(fontFamily = MetinFontu, fontWeight = FontWeight.Medium, fontSize = 11.sp, letterSpacing = 0.8.sp)
)
