package com.example.ternakku.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val SkemaTerang = lightColorScheme(
    primary = Hijau,
    onPrimary = Color.White,
    primaryContainer = HijauMuda,
    onPrimaryContainer = Color(0xFF00210A),
    secondary = Cokelat,
    onSecondary = Color.White,
    secondaryContainer = CokelatMuda,
    onSecondaryContainer = Color(0xFF2B160C),
    tertiary = Kuning,
    onTertiary = Color.Black,
    tertiaryContainer = KuningMuda,
    onTertiaryContainer = Color(0xFF4A3600),
    background = Latar,
    onBackground = Color(0xFF191D17),
    surface = Color.White,
    onSurface = Color(0xFF191D17),
    surfaceVariant = PermukaanVarian,
    onSurfaceVariant = Color(0xFF424940),
    outline = Garis,
    outlineVariant = GarisHalus
)

private val BentukTernak = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp)
)

@Composable
fun TernakkuTheme(content: @Composable () -> Unit) {
    // ikon status bar putih supaya terbaca di atas top bar hijau
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }

    MaterialTheme(
        colorScheme = SkemaTerang,
        typography = Typography, // dari Type.kt bawaan
        shapes = BentukTernak,
        content = content
    )
}