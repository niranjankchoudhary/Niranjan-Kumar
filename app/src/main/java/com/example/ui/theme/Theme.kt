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

private val DarkColorScheme =
  darkColorScheme(
    primary = MediumRose,
    onPrimary = CharcoalGray,
    secondary = DeepRose,
    onSecondary = SoftIvory,
    tertiary = AccentTeal,
    background = Color(0xFF1E1114),
    onBackground = BlushBackground,
    surface = Color(0xFF261217),
    onSurface = BlushBackground,
    surfaceVariant = Color(0xFF3A1E24),
    onSurfaceVariant = MediumRose
  )

private val LightColorScheme =
  lightColorScheme(
    primary = DeepRose,
    onPrimary = SoftIvory,
    secondary = MediumRose,
    onSecondary = SoftIvory,
    tertiary = AccentTeal,
    background = BlushBackground,
    onBackground = CharcoalGray,
    surface = SoftIvory,
    onSurface = CharcoalGray,
    surfaceVariant = BorderPink,
    onSurfaceVariant = DarkRose
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // Set default dynamicColor to false to ensure brand styling shows by default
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
