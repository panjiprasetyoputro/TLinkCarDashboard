package com.toyota.tlinkdashboard.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object CoolwalkColors {
    val Background = Color(0xFF121212)
    val SideRail = Color(0xFF161616)
    val CardSurface = Color(0xFF1E1E1E)
    val CardSurfaceElevated = Color(0xFF262626)
    val CardBorder = Color(0xFF2F2F2F)
    val TextPrimary = Color(0xFFFFFFFF)
    val TextSecondary = Color(0xFFB0B8C4)
    val TextTertiary = Color(0xFF7B8594)
    val AccentBlue = Color(0xFF4285F4)
    val AccentBlueDim = Color(0xFF1A3A6E)
    val AccentGreen = Color(0xFF34A853)
    val AccentGreenBright = Color(0xFF00E676)
    val AccentGreenDim = Color(0xFF163822)
    val AccentAmber = Color(0xFFFBBC04)
    val AccentRed = Color(0xFFEA4335)
    val SpotifyGreen = Color(0xFF1DB954)
    val WazeBlue = Color(0xFF33CCFF)
    val WhatsAppGreen = Color(0xFF25D366)
    val PureBlack = Color(0xFF000000)
}

private val CoolwalkDarkScheme = darkColorScheme(
    primary = CoolwalkColors.AccentBlue,
    onPrimary = Color.White,
    secondary = CoolwalkColors.AccentGreen,
    onSecondary = Color.White,
    background = CoolwalkColors.Background,
    onBackground = CoolwalkColors.TextPrimary,
    surface = CoolwalkColors.CardSurface,
    onSurface = CoolwalkColors.TextPrimary,
    surfaceVariant = CoolwalkColors.CardSurfaceElevated,
    onSurfaceVariant = CoolwalkColors.TextSecondary,
    outline = CoolwalkColors.CardBorder,
    error = CoolwalkColors.AccentRed,
    onError = Color.White
)

private val CoolwalkTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 48.sp,
        lineHeight = 52.sp,
        color = CoolwalkColors.TextPrimary
    ),
    headlineLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 32.sp,
        color = CoolwalkColors.TextPrimary
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        color = CoolwalkColors.TextPrimary
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        color = CoolwalkColors.TextPrimary
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        color = CoolwalkColors.TextPrimary
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        color = CoolwalkColors.TextSecondary
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 18.sp,
        color = CoolwalkColors.TextPrimary
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        color = CoolwalkColors.TextSecondary
    )
)

@Composable
fun TLinkCarDashboardTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = CoolwalkDarkScheme,
        typography = CoolwalkTypography,
        content = content
    )
}
