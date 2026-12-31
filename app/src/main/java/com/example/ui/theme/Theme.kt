package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class TaskAccentColors(
  val highPriority: Color,
  val mediumPriority: Color,
  val lowPriority: Color,
  val personal: Color,
  val education: Color,
  val work: Color,
  val shopping: Color,
  val other: Color,
  val success: Color,
)

private val DarkTaskAccents =
  TaskAccentColors(
    highPriority = YtPriorityHigh,
    mediumPriority = YtPriorityMedium,
    lowPriority = YtPriorityLowDark,
    personal = YtCategoryPersonal,
    education = YtCategoryEducation,
    work = YtCategoryWork,
    shopping = YtCategoryShopping,
    other = YtCategoryOther,
    success = YtSuccessDark,
  )

private val LightTaskAccents =
  TaskAccentColors(
    highPriority = YtPriorityHigh,
    mediumPriority = YtPriorityMedium,
    lowPriority = YtPriorityLowLight,
    personal = Color(0xFFC62828),
    education = Color(0xFFD84315),
    work = YtRedPrimary,
    shopping = Color(0xFFEF6C00),
    other = Color(0xFF606060),
    success = YtSuccessLight,
  )

val LocalTaskAccents = staticCompositionLocalOf { DarkTaskAccents }

private val DarkColorScheme =
  darkColorScheme(
    primary = YtRedPrimary,
    onPrimary = Color.White,
    primaryContainer = YtRedMutedContainer,
    onPrimaryContainer = Color(0xFFFFD6DD),
    secondary = YtRedSecondary,
    onSecondary = Color.White,
    secondaryContainer = YtCardElevated,
    onSecondaryContainer = YtTextPrimary,
    tertiary = YtRedSecondary,
    onTertiary = Color.White,
    tertiaryContainer = YtCardElevated,
    onTertiaryContainer = YtTextPrimary,
    background = YtBackground,
    onBackground = YtTextPrimary,
    surface = YtCard,
    onSurface = YtTextPrimary,
    surfaceVariant = YtCardElevated,
    onSurfaceVariant = YtTextSecondary,
    surfaceContainerLowest = YtBackground,
    surfaceContainerLow = Color(0xFF161616),
    surfaceContainer = YtCard,
    surfaceContainerHigh = YtCardElevated,
    surfaceContainerHighest = Color(0xFF323232),
    outline = YtDivider,
    outlineVariant = YtDivider,
    error = YtRedSecondary,
    onError = Color.White,
    errorContainer = YtRedMutedContainer,
    onErrorContainer = Color(0xFFFFD6DD),
  )

private val LightColorScheme =
  lightColorScheme(
    primary = YtRedPrimary,
    onPrimary = Color.White,
    primaryContainer = YtLightRedContainer,
    onPrimaryContainer = Color(0xFF7A0019),
    secondary = YtRedSecondary,
    onSecondary = Color.White,
    secondaryContainer = YtLightCardElevated,
    onSecondaryContainer = YtLightTextPrimary,
    tertiary = YtRedSecondary,
    onTertiary = Color.White,
    tertiaryContainer = YtLightCardElevated,
    onTertiaryContainer = YtLightTextPrimary,
    background = YtLightBackground,
    onBackground = YtLightTextPrimary,
    surface = YtLightCard,
    onSurface = YtLightTextPrimary,
    surfaceVariant = YtLightCardElevated,
    onSurfaceVariant = YtLightTextSecondary,
    surfaceContainerLowest = YtLightBackground,
    surfaceContainerLow = Color(0xFFF8F8F8),
    surfaceContainer = YtLightCard,
    surfaceContainerHigh = YtLightCardElevated,
    surfaceContainerHighest = Color(0xFFD9D9D9),
    outline = YtLightDivider,
    outlineVariant = YtLightDivider,
    error = Color(0xFFD32F2F),
    onError = Color.White,
    errorContainer = YtLightRedContainer,
    onErrorContainer = Color(0xFF7A0019),
  )

val MyTasksShapes =
  Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(20.dp),
  )

@Composable
fun MyTasksTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
  val accents = if (darkTheme) DarkTaskAccents else LightTaskAccents

  CompositionLocalProvider(LocalTaskAccents provides accents) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = Typography,
      shapes = MyTasksShapes,
      content = content,
    )
  }
}
