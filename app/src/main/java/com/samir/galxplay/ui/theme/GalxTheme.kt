package com.samir.galxplay.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.samir.galxplay.R

object GalxColors {
    val DeepSpace = Color(0xFF000000)
    val SpaceSurface = Color(0xFF0B0C10)
    val GlassFill = Color(0xE0111319)
    val GlassFillStrong = Color(0xF2151820)
    val BadgeBacking = Color(0xEB0D0F14)
    val LiquidHighlight = Color(0x28FFFFFF)
    val GlassBorderTop = Color(0x33FFFFFF)
    val GlassBorderMid = Color(0x18FFFFFF)
    val GlassBorderBottom = Color(0x0CFFFFFF)
    val CosmicViolet = Color(0xFFA78BFA)
    val NebulaCyan = Color(0xFF38BDF8)
    val StarlightText = Color(0xFFF5F7FA)
    val MutedStarText = Color(0xFF8E95A5)
    val SuccessMint = Color(0xFF34D399)
    val WarningAmber = Color(0xFFFBBF24)
}

val BrandLogoFontFamily = FontFamily(
    Font(R.font.pixelify_sans_semibold, FontWeight.Normal),
    Font(R.font.pixelify_sans_semibold, FontWeight.Medium),
    Font(R.font.pixelify_sans_semibold, FontWeight.SemiBold),
    Font(R.font.pixelify_sans_bold, FontWeight.Bold)
)

val BodyFontFamily = FontFamily(
    Font(R.font.plus_jakarta_sans_regular, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans_regular, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans_semibold, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans_semibold, FontWeight.Bold)
)

val PixelFontFamily = BodyFontFamily

private val GalxDarkScheme = darkColorScheme(
    primary = GalxColors.NebulaCyan,
    secondary = GalxColors.CosmicViolet,
    background = GalxColors.DeepSpace,
    surface = GalxColors.SpaceSurface,
    onPrimary = GalxColors.DeepSpace,
    onSecondary = GalxColors.StarlightText,
    onBackground = GalxColors.StarlightText,
    onSurface = GalxColors.StarlightText
)

private val GalxTypography = Typography(
    headlineLarge = TextStyle(
        fontFamily = BodyFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        letterSpacing = (-0.2).sp,
        color = GalxColors.StarlightText
    ),
    titleLarge = TextStyle(
        fontFamily = BodyFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        letterSpacing = 0.sp,
        color = GalxColors.StarlightText
    ),
    titleMedium = TextStyle(
        fontFamily = BodyFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        color = GalxColors.StarlightText
    ),
    bodyMedium = TextStyle(
        fontFamily = BodyFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 19.sp,
        color = GalxColors.MutedStarText
    ),
    labelSmall = TextStyle(
        fontFamily = BodyFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        letterSpacing = 0.2.sp,
        color = GalxColors.StarlightText
    )
)

@Composable
fun GalxPlayTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = GalxDarkScheme,
        typography = GalxTypography,
        content = content
    )
}
