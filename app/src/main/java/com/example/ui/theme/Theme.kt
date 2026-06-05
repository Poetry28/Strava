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

private val DarkColorScheme =
  darkColorScheme(
    primary = ElegantSagePrimary,
    onPrimary = ElegantSageOnPrimary,
    primaryContainer = ElegantSagePrimary,
    onPrimaryContainer = ElegantSageOnPrimary,
    secondary = ElegantMintSecondary,
    onSecondary = ElegantMintOnSecondary,
    secondaryContainer = ElegantDarkSurfaceLight,
    onSecondaryContainer = ElegantDarkTextPrimary,
    background = ElegantDarkBg,
    onBackground = ElegantDarkTextPrimary,
    surface = ElegantDarkSurface,
    onSurface = ElegantDarkTextPrimary,
    surfaceVariant = ElegantDarkSurfaceLight,
    onSurfaceVariant = ElegantDarkTextSecondary,
    outline = ElegantDarkBorder
  )

private val LightColorScheme = DarkColorScheme

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // Dynamic color matches the custom designed look
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme = DarkColorScheme

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}

