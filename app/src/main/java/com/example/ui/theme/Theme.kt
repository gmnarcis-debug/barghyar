package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val DarkColorScheme =
  darkColorScheme(
    primary = AmberVolt,
    onPrimary = Color(0xFF1F1600),
    primaryContainer = AmberDark,
    onPrimaryContainer = AmberGlow,
    secondary = CyanElectric,
    onSecondary = Color(0xFF002026),
    secondaryContainer = CyanMuted,
    onSecondaryContainer = Color(0xFFB3F1FF),
    tertiary = EmeraldSafe,
    onTertiary = Color(0xFF002914),
    tertiaryContainer = EmeraldDark,
    onTertiaryContainer = Color(0xFFB9F6CA),
    error = CrimsonFault,
    onError = Color(0xFF330008),
    errorContainer = CrimsonDark,
    onErrorContainer = Color(0xFFFFD6DA),
    background = NavyDeep,
    onBackground = TextPrimaryDark,
    surface = NavySurface,
    onSurface = TextPrimaryDark,
    surfaceVariant = NavyElevated,
    onSurfaceVariant = TextSecondaryDark,
    surfaceContainerLowest = NavyDeep,
    surfaceContainerLow = Color(0xFF0E1523),
    surfaceContainer = NavySurface,
    surfaceContainerHigh = Color(0xFF16203A),
    surfaceContainerHighest = NavyElevated,
    outline = NavyBorder,
    outlineVariant = Color(0xFF1E2A44),
  )

private val LightColorScheme =
  lightColorScheme(
    primary = CobaltPrimary,
    onPrimary = Color.White,
    primaryContainer = CobaltContainer,
    onPrimaryContainer = Color(0xFF001A52),
    secondary = CopperSecondary,
    onSecondary = Color.White,
    secondaryContainer = CopperContainer,
    onSecondaryContainer = Color(0xFF3B1100),
    tertiary = TealTertiary,
    onTertiary = Color.White,
    tertiaryContainer = TealContainer,
    onTertiaryContainer = Color(0xFF00201C),
    error = Color(0xFFC62828),
    onError = Color.White,
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    background = DaylightBg,
    onBackground = TextPrimaryLight,
    surface = DaylightSurface,
    onSurface = TextPrimaryLight,
    surfaceVariant = DaylightElevated,
    onSurfaceVariant = TextSecondaryLight,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF8FAFD),
    surfaceContainer = DaylightSurface,
    surfaceContainerHigh = Color(0xFFF0F4FA),
    surfaceContainerHighest = DaylightElevated,
    outline = DaylightBorder,
    outlineVariant = Color(0xFFE6ECF6),
  )

val AppShapes =
  Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
  )

enum class ThemeMode {
  DARK,
  LIGHT,
  SYSTEM,
}

/** آیا تم فعلی برنامه تاریک است؟ (برای رنگ‌های سفارشی که از colorScheme نمی‌آیند) */
val LocalDarkTheme = staticCompositionLocalOf { true }

@Composable
fun BarghYarTheme(
  themeMode: ThemeMode = ThemeMode.DARK,
  content: @Composable () -> Unit,
) {
  val useDark =
    when (themeMode) {
      ThemeMode.DARK -> true
      ThemeMode.LIGHT -> false
      ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
  val colorScheme = if (useDark) DarkColorScheme else LightColorScheme

  // رابط فارسی همیشه راست‌به‌چپ است، فارغ از زبان گوشی
  CompositionLocalProvider(
    LocalLayoutDirection provides LayoutDirection.Rtl,
    LocalDarkTheme provides useDark,
  ) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = AppTypography,
      shapes = AppShapes,
      content = content,
    )
  }
}
