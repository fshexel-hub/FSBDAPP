package com.example.ui.theme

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
    primary = BadmintonBrightGreen,
    onPrimary = Color.White,
    primaryContainer = BadmintonDarkGreen,
    onPrimaryContainer = BadmintonSoftGreen,
    secondary = BadmintonYellow,
    onSecondary = Color.Black,
    tertiary = BadmintonGold,
    onTertiary = Color.Black,
    background = CourtBackgroundDark,
    onBackground = OnCourtDark,
    surface = CourtSurfaceDark,
    onSurface = OnCourtDark,
    error = Color(0xFFCF6679),
    onError = Color.Black
)

private val LightColorScheme = lightColorScheme(
    primary = BadmintonBrightGreen,
    onPrimary = Color.White,
    primaryContainer = CourtSurfaceLight,
    onPrimaryContainer = BadmintonDarkGreen,
    secondary = BadmintonYellow,
    onSecondary = Color.Black,
    tertiary = BadmintonGold,
    onTertiary = Color.Black,
    background = CourtBackgroundLight,
    onBackground = OnCourtLight,
    surface = Color.White,
    onSurface = OnCourtLight,
    error = Color(0xFFB00020),
    onError = Color.White
)

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // Force Badminton theme by default (disable dynamic colors to keep court vibe)
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme =
    when {
      dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      }

      darkTheme -> DarkColorScheme
      else -> LightColorScheme
    }

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
