package com.example.stilanaliz.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val StilRenkleri = lightColorScheme(
    primary = Kahve,
    onPrimary = Krem,
    primaryContainer = KaramelAcik,
    onPrimaryContainer = Kahve,
    secondary = Karamel,
    onSecondary = Krem,
    secondaryContainer = KaramelAcik,
    onSecondaryContainer = Kahve,
    tertiary = Arduvaz,
    onTertiary = Krem,
    background = Bej,
    onBackground = KoyuMetin,
    surface = Krem,
    onSurface = KoyuMetin,
    surfaceVariant = Color(0xFFE6DDD2),
    onSurfaceVariant = YumusakMetin,
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Krem,
    surfaceContainer = Color(0xFFF5EFE8),
    surfaceContainerHigh = Color(0xFFF2EBE2),
    surfaceContainerHighest = Color(0xFFEDE4D8),
    outline = Vizon,
    outlineVariant = Sis,
)

// Uygulama her zaman kendi markalı açık temasını kullanır
@Composable
fun StilAnalizTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = StilRenkleri,
        typography = Typography,
        content = content
    )
}
