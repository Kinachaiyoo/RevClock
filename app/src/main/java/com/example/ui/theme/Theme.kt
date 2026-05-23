package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color

private val DarkColorScheme =
  darkColorScheme(
    primary = ImmersiveAccent,
    secondary = ImmersiveSubtext,
    tertiary = ImmersiveNavActiveBg,
    background = ImmersiveBackground,
    surface = ImmersiveSurface,
    surfaceVariant = ImmersiveSurfaceVariant,
    outline = ImmersiveBorder,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = ImmersiveNavActiveIcon,
    onBackground = ImmersiveText,
    onSurface = ImmersiveText,
    onSurfaceVariant = ImmersiveText
  )

private val LightColorScheme =
  lightColorScheme(
    primary = ImmersiveAccent,
    secondary = ImmersiveSubtext,
    tertiary = ImmersiveNavActiveBg,
    background = ImmersiveBackground,
    surface = ImmersiveSurface,
    surfaceVariant = ImmersiveSurfaceVariant,
    outline = ImmersiveBorder,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = ImmersiveNavActiveIcon,
    onBackground = ImmersiveText,
    onSurface = ImmersiveText,
    onSurfaceVariant = ImmersiveText
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  dynamicColor: Boolean = false, // Disable dynamic color to enforce immersive theme
  content: @Composable () -> Unit,
) {
  val colorScheme = DarkColorScheme // Force immersive dark theme

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
