package com.example.mob_kv.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val DarkColorScheme = darkColorScheme(
    primary = Purple80,
    secondary = PurpleGrey80,
    tertiary = Pink80
)

private val LightColorScheme = lightColorScheme(
    primary = Purple40,
    secondary = PurpleGrey40,
    tertiary = Pink40

    /* Other default colors to override
    background = Color(0xFFFFFBFE),
    surface = Color(0xFFFFFBFE),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color(0xFF1C1B1F),
    onSurface = Color(0xFF1C1B1F),
    */
)

private val RetroColorScheme = darkColorScheme(
    primary          = CRTGreen,
    onPrimary        = SpaceBlack,
    secondary        = LaserRed,
    onSecondary      = StarWhite,
    tertiary         = AlienGreen,
    background       = SpaceBlack,
    onBackground     = StarWhite,
    surface          = HullGrey,
    onSurface        = StarWhite,
    error            = LaserRed,
    onError          = SpaceBlack,
)

val RetroFontFamily = FontFamily.Monospace
val RetroTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = RetroFontFamily, fontWeight = FontWeight.Bold, fontSize = 42.sp,
        color = CRTGreen, letterSpacing = 4.sp
    ),
    displayMedium = TextStyle(
        fontFamily = RetroFontFamily, fontWeight = FontWeight.Bold, fontSize = 32.sp,
        color = CRTGreen, letterSpacing = 3.sp
    ),
    headlineLarge = TextStyle(
        fontFamily = RetroFontFamily, fontWeight = FontWeight.Bold, fontSize = 24.sp,
        color = StarWhite, letterSpacing = 2.sp
    ),
    titleLarge = TextStyle(
        fontFamily = RetroFontFamily, fontWeight = FontWeight.Bold, fontSize = 20.sp,
        color = CRTGreen
    ),
    bodyLarge = TextStyle(
        fontFamily = RetroFontFamily, fontSize = 16.sp, color = StarWhite
    ),
    bodyMedium = TextStyle(
        fontFamily = RetroFontFamily, fontSize = 14.sp, color = StarWhite
    ),
    labelLarge = TextStyle(
        fontFamily = RetroFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp,
        color = SpaceBlack, letterSpacing = 1.sp
    ),
)

@Composable
fun mob_kvTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
      dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      }
      darkTheme -> DarkColorScheme
      else -> LightColorScheme
    }

    MaterialTheme(
      colorScheme = RetroColorScheme,
      typography = RetroTypography,
      content = content
    )
}