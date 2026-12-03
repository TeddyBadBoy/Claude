package com.bmw.carlauncher.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.bmw.carlauncher.model.DriveMode
import com.example.R

val ChakraPetchFamily = FontFamily(
    Font(R.font.chakra_petch, FontWeight.Normal),
    Font(R.font.chakra_petch, FontWeight.Medium),
    Font(R.font.chakra_petch, FontWeight.SemiBold),
    Font(R.font.chakra_petch, FontWeight.Bold)
)

val RajdhaniFamily = FontFamily(
    Font(R.font.rajdhani, FontWeight.Normal),
    Font(R.font.rajdhani, FontWeight.Medium),
    Font(R.font.rajdhani, FontWeight.SemiBold),
    Font(R.font.rajdhani, FontWeight.Bold)
)

val InterFamily = FontFamily(
    Font(R.font.inter, FontWeight.Normal),
    Font(R.font.inter, FontWeight.Medium),
    Font(R.font.inter, FontWeight.SemiBold)
)

/**
 * Color tokens calibrated to the authentic BMW X3 (F25, 2013) instrument cluster:
 * matte anthracite charcoal housing, satin-silver gauge rings, and 605nm BMW red-orange
 * (vermilion-amber) illumination.
 */
@Immutable
data class CockpitColors(
    val background: Color,
    val surfacePanel: Color,
    val surfaceElevated: Color,
    val borderSubtle: Color,
    val borderActive: Color,
    val amberPrimary: Color,
    val amberGlow: Color,
    val amberMuted: Color,
    val tungstenText: Color,
    val secondaryText: Color,
    val redline: Color,
    val gpsOk: Color,
    val chargingAmber: Color,
    val gaugeTrack: Color,
    val bezelSilverLight: Color,
    val bezelSilverMid: Color,
    val bezelSilverDark: Color
)

// Authentic BMW X3 F25 (2013) OEM Red-Orange & Matte Anthracite palette
private val F25ComfortPalette = CockpitColors(
    background = Color(0xFF0A0B0D),
    surfacePanel = Color(0xD9141619),
    surfaceElevated = Color(0xEB1D2024),
    borderSubtle = Color(0xFF34383E),
    borderActive = Color(0xFFFF3D14),
    amberPrimary = Color(0xFFFF3D14),      // Iconic BMW F25 605nm red-orange dial illumination
    amberGlow = Color(0xFFFF6E2E),         // Luminous needle core & active glow
    amberMuted = Color(0xFF8A220D),        // Deep red-orange secondary ticks / container
    tungstenText = Color(0xFFF6F2EC),      // High-contrast F25 crisp warm white
    secondaryText = Color(0xFF9EA4AC),     // Satin anthracite-silver label text
    redline = Color(0xFFE61919),           // Deep crimson warning / redline
    gpsOk = Color(0xFF1ED760),             // BMW F25 emerald green indicator LED
    chargingAmber = Color(0xFFFFB300),     // F25 bottom cluster yellow-amber indicator LED
    gaugeTrack = Color(0xFF212429),
    bezelSilverLight = Color(0xFFD6DCE2),  // F25 brushed satin-chrome gauge ring highlight
    bezelSilverMid = Color(0xFF8C939B),
    bezelSilverDark = Color(0xFF3E4349)
)

// Intense BMW X3 F25 Sport Crimson-Orange palette
private val F25SportPalette = CockpitColors(
    background = Color(0xFF08090B),
    surfacePanel = Color(0xD9161417),
    surfaceElevated = Color(0xEB211C1E),
    borderSubtle = Color(0xFF423030),
    borderActive = Color(0xFFFF2A0A),
    amberPrimary = Color(0xFFFF2E0D),
    amberGlow = Color(0xFFFF5E24),
    amberMuted = Color(0xFF961A0A),
    tungstenText = Color(0xFFFAF6F2),
    secondaryText = Color(0xFFB09A96),
    redline = Color(0xFFFF0F23),
    gpsOk = Color(0xFF1ED760),
    chargingAmber = Color(0xFFFFA800),
    gaugeTrack = Color(0xFF261D1E),
    bezelSilverLight = Color(0xFFE0E5EB),
    bezelSilverMid = Color(0xFF939AA2),
    bezelSilverDark = Color(0xFF43484E)
)

// Low-Glare BMW X3 F25 Night Driving Red-Orange palette
private val F25NightPalette = CockpitColors(
    background = Color(0xFF050607),
    surfacePanel = Color(0xD90E1012),
    surfaceElevated = Color(0xEB15181B),
    borderSubtle = Color(0xFF26292E),
    borderActive = Color(0xFFD9310E),
    amberPrimary = Color(0xFFE03310),
    amberGlow = Color(0xFFFF5921),
    amberMuted = Color(0xFF6B1908),
    tungstenText = Color(0xFFE3D5C8),
    secondaryText = Color(0xFF7D838A),
    redline = Color(0xFFB81818),
    gpsOk = Color(0xFF1AA64C),
    chargingAmber = Color(0xFFD99500),
    gaugeTrack = Color(0xFF181A1E),
    bezelSilverLight = Color(0xFF9EA5AD),
    bezelSilverMid = Color(0xFF636970),
    bezelSilverDark = Color(0xFF2B2F34)
)

val LocalCockpitColors = staticCompositionLocalOf { F25ComfortPalette }

val CockpitTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = ChakraPetchFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 62.sp,
        lineHeight = 64.sp,
        letterSpacing = (-1.5).sp
    ),
    displayMedium = TextStyle(
        fontFamily = ChakraPetchFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 36.sp,
        lineHeight = 40.sp,
        letterSpacing = (-0.5).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = RajdhaniFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 28.sp,
        letterSpacing = 1.2.sp
    ),
    titleLarge = TextStyle(
        fontFamily = RajdhaniFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 24.sp,
        letterSpacing = 1.0.sp
    ),
    titleMedium = TextStyle(
        fontFamily = RajdhaniFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.8.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = InterFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 15.sp,
        lineHeight = 20.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = InterFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    labelLarge = TextStyle(
        fontFamily = RajdhaniFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        lineHeight = 16.sp,
        letterSpacing = 1.2.sp
    ),
    labelMedium = TextStyle(
        fontFamily = ChakraPetchFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.8.sp
    ),
    labelSmall = TextStyle(
        fontFamily = RajdhaniFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        lineHeight = 13.sp,
        letterSpacing = 1.0.sp
    )
)

@Composable
fun BmwAmberTheme(
    driveMode: DriveMode = DriveMode.COMFORT,
    content: @Composable () -> Unit
) {
    val palette = when (driveMode) {
        DriveMode.COMFORT -> F25ComfortPalette
        DriveMode.SPORT -> F25SportPalette
        DriveMode.NIGHT -> F25NightPalette
    }

    val colorScheme = darkColorScheme(
        primary = palette.amberPrimary,
        onPrimary = Color(0xFF0A0B0D),
        primaryContainer = palette.amberMuted,
        onPrimaryContainer = palette.tungstenText,
        secondary = palette.amberGlow,
        onSecondary = Color(0xFF0A0B0D),
        background = palette.background,
        onBackground = palette.tungstenText,
        surface = palette.surfacePanel,
        onSurface = palette.tungstenText,
        surfaceVariant = palette.surfaceElevated,
        onSurfaceVariant = palette.secondaryText,
        outline = palette.borderSubtle,
        error = palette.redline,
        onError = palette.tungstenText
    )

    CompositionLocalProvider(LocalCockpitColors provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = CockpitTypography,
            content = content
        )
    }
}
