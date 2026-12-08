package uz.asakaziyo.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uz.asakaziyo.app.R

/**
 * ASAKA ZIYO v9.0.0 — Premium Islamic Minimalism Design System
 *
 * Strictly synchronized with `/shared/design-tokens.json`:
 * - OLED Black (#030706), Deep Forest (#091310), Elevated Surface (#11221C)
 * - Deep Emerald (#064E3B), Forest Green (#0B3B2D), Vivid Emerald (#10B981)
 * - Champagne Gold (#C8A85E), Soft Gold (#D8BC78), Muted Bronze (#9A7830)
 * - Warm Ivory (#F7F4EC), Pearl White (#FCFBF8), Sandstone (#E8E1D3), Graphite (#091813)
 */
object AsakaColors {
    val DeepEmerald = Color(0xFF064E3B)
    val ForestGreen = Color(0xFF0B3B2D)
    val OledBlack = Color(0xFF030706)
    val MidnightGreen = Color(0xFF091310)
    val EmeraldSurface = Color(0xFF11221C)
    val EmeraldPrimary = Color(0xFF064E3B)
    val EmeraldBright = Color(0xFF10B981)
    val ChampagneGold = Color(0xFFC8A85E)
    val GoldLuminous = Color(0xFFD8BC78)
    val GoldDeep = Color(0xFF9A7830)
    val WarmIvory = Color(0xFFF7F4EC)
    val IvorySurface = Color(0xFFFFFFFF)
    val IvoryMuted = Color(0xFFE8E1D3)
    val Graphite = Color(0xFF091813)
    val GraphiteMuted = Color(0xFF2B463E)
    val DarkTextPrimary = Color(0xFFF7F4EC)
    val DarkTextSecondary = Color(0xFFCFDCD6)
    val DangerRose = Color(0xFFFB7185)
    val InfoSky = Color(0xFF38BDF8)
}

@Immutable
data class AsakaExtendedColors(
    val isDark: Boolean,
    val backgroundGradient: Brush,
    val glassSurface: Color,
    val glassSurfaceElevated: Color,
    val luminousBorder: Color,
    val goldAccent: Color,
    val goldSoftBg: Color,
    val emeraldAccent: Color,
    val emeraldSoftBg: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val navBarSurface: Color,
    val danger: Color
)

private val DarkExtendedColors = AsakaExtendedColors(
    isDark = true,
    backgroundGradient = Brush.verticalGradient(
        colors = listOf(Color(0xFF062019), AsakaColors.MidnightGreen, AsakaColors.OledBlack)
    ),
    glassSurface = Color(0xC2091310),
    glassSurfaceElevated = Color(0xE611221C),
    luminousBorder = Color(0x3AC8A85E),
    goldAccent = AsakaColors.ChampagneGold,
    goldSoftBg = Color(0x24C8A85E),
    emeraldAccent = AsakaColors.EmeraldBright,
    emeraldSoftBg = Color(0x2410B981),
    textPrimary = AsakaColors.DarkTextPrimary,
    textSecondary = AsakaColors.DarkTextSecondary,
    textMuted = Color(0xFF8BA49B),
    navBarSurface = Color(0xF2050D0B),
    danger = AsakaColors.DangerRose
)

private val LightExtendedColors = AsakaExtendedColors(
    isDark = false,
    backgroundGradient = Brush.verticalGradient(
        colors = listOf(AsakaColors.WarmIvory, Color(0xFFF1EDE3), AsakaColors.WarmIvory)
    ),
    glassSurface = Color(0xCCFCFAF5),
    glassSurfaceElevated = Color(0xFFFCFBF8),
    luminousBorder = Color(0x24064E3B),
    goldAccent = AsakaColors.GoldDeep,
    goldSoftBg = Color(0x1EC8A85E),
    emeraldAccent = AsakaColors.EmeraldPrimary,
    emeraldSoftBg = Color(0x17064E3B),
    textPrimary = AsakaColors.Graphite,
    textSecondary = AsakaColors.GraphiteMuted,
    textMuted = Color(0xFF556E65),
    navBarSurface = Color(0xF5FCFBF8),
    danger = Color(0xFFBE123C)
)

val LocalAsakaColors = staticCompositionLocalOf { DarkExtendedColors }

private val AsakaDarkColorScheme = darkColorScheme(
    primary = AsakaColors.EmeraldBright,
    onPrimary = AsakaColors.OledBlack,
    primaryContainer = AsakaColors.DeepEmerald,
    onPrimaryContainer = AsakaColors.DarkTextPrimary,
    secondary = AsakaColors.ChampagneGold,
    onSecondary = AsakaColors.OledBlack,
    background = AsakaColors.OledBlack,
    onBackground = AsakaColors.DarkTextPrimary,
    surface = AsakaColors.MidnightGreen,
    onSurface = AsakaColors.DarkTextPrimary,
    surfaceVariant = AsakaColors.EmeraldSurface,
    onSurfaceVariant = AsakaColors.DarkTextSecondary,
    outline = Color(0x40C8A85E),
    error = AsakaColors.DangerRose
)

private val AsakaLightColorScheme = lightColorScheme(
    primary = AsakaColors.DeepEmerald,
    onPrimary = Color.White,
    primaryContainer = AsakaColors.IvoryMuted,
    onPrimaryContainer = AsakaColors.Graphite,
    secondary = AsakaColors.GoldDeep,
    onSecondary = Color.White,
    background = AsakaColors.WarmIvory,
    onBackground = AsakaColors.Graphite,
    surface = AsakaColors.IvorySurface,
    onSurface = AsakaColors.Graphite,
    surfaceVariant = AsakaColors.IvoryMuted,
    onSurfaceVariant = AsakaColors.GraphiteMuted,
    outline = Color(0x24064E3B),
    error = Color(0xFFBE123C)
)

val AsakaDisplayFontFamily = FontFamily(
    Font(R.font.playfair_display, FontWeight.Bold)
)

val AsakaBodyFontFamily = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans, FontWeight.Bold)
)

val AsakaArabicFontFamily = FontFamily(
    Font(R.font.amiri, FontWeight.Normal),
    Font(R.font.amiri, FontWeight.Bold)
)

val AsakaTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = AsakaDisplayFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.3).sp
    ),
    headlineSmall = TextStyle(
        fontFamily = AsakaDisplayFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 29.sp,
        letterSpacing = (-0.2).sp
    ),
    titleMedium = TextStyle(
        fontFamily = AsakaBodyFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 17.sp,
        lineHeight = 23.sp
    ),
    titleSmall = TextStyle(
        fontFamily = AsakaBodyFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 20.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = AsakaBodyFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp
    ),
    bodySmall = TextStyle(
        fontFamily = AsakaBodyFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 19.sp
    ),
    labelMedium = TextStyle(
        fontFamily = AsakaBodyFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.3.sp
    )
)

val AsakaShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun AsakaZiyoTheme(
    themeMode: String = "dark",
    reducedMotion: Boolean = false,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        "light" -> false
        "system" -> isSystemInDarkTheme()
        else -> true
    }
    val extended = if (isDark) DarkExtendedColors else LightExtendedColors
    val colorScheme = if (isDark) AsakaDarkColorScheme else AsakaLightColorScheme

    CompositionLocalProvider(
        LocalAsakaColors provides extended,
        LocalReducedMotion provides reducedMotion
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AsakaTypography,
            shapes = AsakaShapes,
            content = content
        )
    }
}
