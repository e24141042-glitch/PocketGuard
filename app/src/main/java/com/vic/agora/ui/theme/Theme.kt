package com.vic.agora.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF81D4FA),  // blue_200
    secondary = Color(0xFFA5D6A7), // green_200
    tertiary = Color(0xFF2196F3),  // blue_500
    background = Color.Black,
    surface = Color.Black,
    onPrimary = Color.Black,
    onSecondary = Color.Black,
    onTertiary = Color.Black,
    onBackground = Color.White,
    onSurface = Color.White,
    error = Color(0xFFF44336),     // red_500
    onError = Color.White
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF2196F3),  // blue_500
    secondary = Color(0xFF4CAF50), // green_500
    tertiary = Color(0xFF1976D2),  // blue_700
    background = Color.White,
    surface = Color.White,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color.Black,
    onSurface = Color.Black,
    error = Color(0xFFF44336),     // red_500
    onError = Color.White
)

private val BlueLightColorScheme = lightColorScheme(
    primary = Color(0xFF2196F3),  // blue_500
    secondary = Color(0xFF81D4FA), // blue_200
    tertiary = Color(0xFF1976D2),  // blue_700
    background = Color.White,
    surface = Color.White,
    onPrimary = Color.White,
    onSecondary = Color.Black,
    onTertiary = Color.White,
    onBackground = Color.Black,
    onSurface = Color.Black,
    error = Color(0xFFF44336),     // red_500
    onError = Color.White
)

private val BlueDarkColorScheme = darkColorScheme(
    primary = Color(0xFF81D4FA),  // blue_200
    secondary = Color(0xFF2196F3), // blue_500
    tertiary = Color(0xFF1976D2),  // blue_700
    background = Color.Black,
    surface = Color.Black,
    onPrimary = Color.Black,
    onSecondary = Color.Black,
    onTertiary = Color.Black,
    onBackground = Color.White,
    onSurface = Color.White,
    error = Color(0xFFF44336),     // red_500
    onError = Color.White
)

private val GreenLightColorScheme = lightColorScheme(
    primary = Color(0xFF4CAF50),  // green_500
    secondary = Color(0xFFA5D6A7), // green_200
    tertiary = Color(0xFF388E3C),  // green_700
    background = Color.White,
    surface = Color.White,
    onPrimary = Color.White,
    onSecondary = Color.Black,
    onTertiary = Color.White,
    onBackground = Color.Black,
    onSurface = Color.Black,
    error = Color(0xFFF44336),     // red_500
    onError = Color.White
)

private val GreenDarkColorScheme = darkColorScheme(
    primary = Color(0xFFA5D6A7),  // green_200
    secondary = Color(0xFF4CAF50), // green_500
    tertiary = Color(0xFF388E3C),  // green_700
    background = Color.Black,
    surface = Color.Black,
    onPrimary = Color.Black,
    onSecondary = Color.Black,
    onTertiary = Color.Black,
    onBackground = Color.White,
    onSurface = Color.White,
    error = Color(0xFFF44336),     // red_500
    onError = Color.White
)

@Composable
fun AgoraTheme(
    themeOption: ThemeOption = ThemeOption.System,
    dynamicColor: Boolean = themeOption == ThemeOption.System,
    content: @Composable () -> Unit
) {
    val isDark = when (themeOption) {
        ThemeOption.System -> isSystemInDarkTheme()
        ThemeOption.Light -> false
        ThemeOption.Dark -> true
        ThemeOption.Blue -> isSystemInDarkTheme()
        ThemeOption.Green -> isSystemInDarkTheme()
    }

    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        else -> when (themeOption) {
            ThemeOption.Blue -> if (isDark) BlueDarkColorScheme else BlueLightColorScheme
            ThemeOption.Green -> if (isDark) GreenDarkColorScheme else GreenLightColorScheme
            else -> if (isDark) DarkColorScheme else LightColorScheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}