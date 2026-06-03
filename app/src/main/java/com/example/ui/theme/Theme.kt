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
    primary = RoyalGold,
    secondary = BrightGold,
    tertiary = DarkGold,
    background = DeepDarkBlue,
    surface = LuxuryCardBlue,
    onPrimary = DeepDarkBlue,
    onSecondary = DeepDarkBlue,
    onBackground = CharcoalGray,
    onSurface = CharcoalGray
  )

private val LightColorScheme =
  lightColorScheme(
    primary = DarkGold,
    secondary = RoyalGold,
    tertiary = BrightGold,
    background = LightCream,
    surface = Color.White,
    onPrimary = Color.White,
    onSecondary = DeepDarkBlue,
    onBackground = DeepDarkBlue,
    onSurface = DeepDarkBlue
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = false, // Forced false for consistent elite Light Cream boutique look
  // Disabling OS dynamic coloring to preserve our custom luxury brand aesthetic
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
