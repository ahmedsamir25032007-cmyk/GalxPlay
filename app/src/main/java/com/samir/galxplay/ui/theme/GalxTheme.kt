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
    val DeepSpace = Color(0xFF05060C)
    val SpaceSurface = Color(0xFF0C1020)
    val GlassFill = Color(0x9E12172B)
    val GlassFillStrong = Color(0xCC161C36)
    val BadgeBacking = Color(0xDC060914)
    val LiquidHighlight = Color(0x52FFFFFF)
    val GlassBorderTop = Color(0x4AFFFFFF)
    val GlassBorderMid = Color(0x2A22D3EE)
    val GlassBorderBottom = Color(0x228B5CF6)
    val CosmicViolet = Color(0xFF8B5CF6)
    val NebulaCyan = Color(0xFF22D3EE)
    val StarlightText = Color(0xFFF4F7FF)
    val MutedStarText = Color(0xFF9BA5C6)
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
        fontFamily = PixelFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        letterSpacing = 1.2.sp,
        color = GalxColors.StarlightText
    ),
    titleLarge = TextStyle(
        fontFamily = PixelFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        letterSpacing = 0.8.sp,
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
        fontFamily = PixelFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        letterSpacing = 0.6.sp,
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
