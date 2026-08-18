package com.qrmark.app.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat

/**
 * Dark-only palette. Near-black surfaces with a restrained cyan accent keep the
 * look modern and minimal, and give scanned QR images (rendered white-on-dark)
 * enough contrast to stay scannable straight off the screen.
 */
private val Accent = Color(0xFF4DD0E1)
private val Background = Color(0xFF0E0F12)
private val Surface = Color(0xFF16181D)
private val SurfaceHigh = Color(0xFF1E2128)
private val OnSurface = Color(0xFFE6E8EC)
private val OnSurfaceMuted = Color(0xFF9BA1AC)
private val Danger = Color(0xFFFF6B6B)

private val QrMarkColors = darkColorScheme(
    primary = Accent,
    onPrimary = Color(0xFF00272C),
    primaryContainer = Color(0xFF204E55),
    onPrimaryContainer = Color(0xFFB8ECF3),
    secondary = OnSurfaceMuted,
    onSecondary = Color(0xFF14161A),
    background = Background,
    onBackground = OnSurface,
    surface = Surface,
    onSurface = OnSurface,
    surfaceVariant = SurfaceHigh,
    onSurfaceVariant = OnSurfaceMuted,
    error = Danger,
    onError = Color(0xFF3A0A0A),
    outline = Color(0xFF3A3F49),
    outlineVariant = Color(0xFF2A2E36),
)

private val QrMarkTypography = Typography(
    titleLarge = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.sp),
    titleMedium = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.SemiBold),
    bodyMedium = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Normal),
    bodySmall = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Normal),
    labelLarge = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Medium),
)

/**
 * Always dark, regardless of system setting — [isSystemInDarkTheme] is deliberately
 * not consulted, per the app's dark-only design.
 */
@Composable
fun QrMarkTheme(content: @Composable () -> Unit) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = Background.value.toInt()
            window.navigationBarColor = Background.value.toInt()
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = false
                isAppearanceLightNavigationBars = false
            }
        }
    }
    MaterialTheme(
        colorScheme = QrMarkColors,
        typography = QrMarkTypography,
        content = content,
    )
}
