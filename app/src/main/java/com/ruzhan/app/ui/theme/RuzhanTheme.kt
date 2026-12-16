package com.ruzhan.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.ruzhan.app.ui.theme.RuzhanThemeMode

private val RuzhanLightColors = lightColorScheme(
    primary = Color(0xFF76533D),
    onPrimary = Color(0xFFFFFFFF),
    secondary = Color(0xFF687565),
    onSecondary = Color(0xFFFFFFFF),
    background = Color(0xFFF7F4EE),
    onBackground = Color(0xFF29251F),
    surface = Color(0xFFFFFEFA),
    onSurface = Color(0xFF29251F),
    surfaceVariant = Color(0xFFEEE8DE),
    onSurfaceVariant = Color(0xFF6E665C),
    outline = Color(0xFFDED5C9),
)

private val RuzhanDarkColors = darkColorScheme(
    primary = Color(0xFFD6B28A),
    onPrimary = Color(0xFF241B14),
    secondary = Color(0xFFA9B49F),
    onSecondary = Color(0xFF20251E),
    background = Color(0xFF171614),
    onBackground = Color(0xFFF2EDE5),
    surface = Color(0xFF211F1C),
    onSurface = Color(0xFFF2EDE5),
    surfaceVariant = Color(0xFF302C27),
    onSurfaceVariant = Color(0xFFC2B9AE),
    outline = Color(0xFF494138),
)

private val RuzhanTypography = Typography()

@Composable
fun RuzhanTheme(
    mode: RuzhanThemeMode = RuzhanThemeMode.SYSTEM,
    content: @Composable () -> Unit,
) {
    val useDarkTheme = when (mode) {
        RuzhanThemeMode.SYSTEM -> isSystemInDarkTheme()
        RuzhanThemeMode.LIGHT -> false
        RuzhanThemeMode.DARK -> true
    }
    val colorScheme = if (useDarkTheme) RuzhanDarkColors else RuzhanLightColors
    MaterialTheme(
        colorScheme = colorScheme,
        typography = RuzhanTypography,
        content = content,
    )
}
