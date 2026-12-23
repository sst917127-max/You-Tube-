package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme =
  darkColorScheme(
    primary = YouTubeRed,
    onPrimary = YouTubeWhite,
    background = YouTubeBlack,
    onBackground = YouTubeWhite,
    surface = YouTubeDarkSurface,
    onSurface = YouTubeWhite,
    surfaceVariant = YouTubeCardDark,
    onSurfaceVariant = YouTubeWhite,
    outline = YouTubeGrey
  )

private val LightColorScheme =
  lightColorScheme(
    primary = YouTubeRed,
    onPrimary = YouTubeWhite,
    background = YouTubeLightBackground,
    onBackground = YouTubeBlack,
    surface = YouTubeLightSurface,
    onSurface = YouTubeBlack,
    surfaceVariant = YouTubeLightGrey,
    onSurfaceVariant = YouTubeBlack,
    outline = YouTubeGrey
  )

@Composable
fun YouTubeTheme(
  darkTheme: Boolean = true,
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
