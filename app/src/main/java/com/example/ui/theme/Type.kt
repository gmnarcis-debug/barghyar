package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

/** وزیرمتن با وزن‌های واقعی (دیگر بولد کاذب ساخته نمی‌شود). */
val VazirmatnFamily =
  FontFamily(
    Font(R.font.vazirmatn_regular, FontWeight.Normal),
    Font(R.font.vazirmatn_medium, FontWeight.Medium),
    Font(R.font.vazirmatn_semibold, FontWeight.SemiBold),
    Font(R.font.vazirmatn_bold, FontWeight.Bold),
    Font(R.font.vazirmatn_extrabold, FontWeight.ExtraBold),
  )

val JetBrainsMonoFamily = FontFamily(Font(R.font.jetbrains_mono, FontWeight.Normal))

private fun vz(weight: FontWeight, size: Int, line: Int) =
  TextStyle(
    fontFamily = VazirmatnFamily,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = line.sp,
  )

val AppTypography =
  Typography(
    displayLarge = vz(FontWeight.ExtraBold, 34, 46),
    displayMedium = vz(FontWeight.ExtraBold, 28, 40),
    displaySmall = vz(FontWeight.Bold, 24, 34),
    headlineLarge = vz(FontWeight.ExtraBold, 26, 38),
    headlineMedium = vz(FontWeight.ExtraBold, 22, 34),
    headlineSmall = vz(FontWeight.Bold, 19, 29),
    titleLarge = vz(FontWeight.Bold, 18, 28),
    titleMedium = vz(FontWeight.SemiBold, 16, 26),
    titleSmall = vz(FontWeight.SemiBold, 14, 22),
    bodyLarge = vz(FontWeight.Normal, 15, 27),
    bodyMedium = vz(FontWeight.Normal, 13, 23),
    bodySmall = vz(FontWeight.Normal, 12, 20),
    labelLarge = vz(FontWeight.SemiBold, 14, 22),
    labelMedium = vz(FontWeight.Medium, 12, 18),
    labelSmall = vz(FontWeight.Medium, 11, 16),
  )
