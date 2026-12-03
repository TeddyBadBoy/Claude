package com.bmw.carlauncher.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeDown
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.CastConnected
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.GpsNotFixed
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.WbCloudy
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bmw.carlauncher.model.CockpitUiState
import com.bmw.carlauncher.model.DriveMode
import com.bmw.carlauncher.model.InstalledApp
import com.bmw.carlauncher.model.KnownAutoApps
import com.bmw.carlauncher.model.SpeedUnit
import com.bmw.carlauncher.theme.ChakraPetchFamily
import com.bmw.carlauncher.theme.LocalCockpitColors
import com.example.R
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Symmetrical Twin-Dial BMW X3 F25 Cockpit View inspired by classic automotive dual-gauge launchers:
 * - Minimalist top bar with curved visor highlight & giant high-contrast digital clock
 * - Left glowing circular Music Pod (Spotify / YouTube Music launch + Prev/Play/Next + Vol)
 * - Center perspective road horizon with BMW X3 F25 rear silhouette + Vehicle Status & Weather
 * - Right glowing circular BMW X3 F25 Speedometer Pod (0-260 km/h + OBC Trip readout)
 * - Bottom 3-dome sculpted arch dock (Waze Split | Yanosik Split | Apps | Maps Split | Grid/Status)
 */
@Composable
fun TwinDialCockpitLayout(
    state: CockpitUiState,
    onCycleDriveMode: () -> Unit,
    onToggleNightDimmer: () -> Unit,
    onResetTrip: () -> Unit,
    onRequestLocationPermission: () -> Unit,
    onRefreshWeather: () -> Unit,
    onLaunchNavSplitScreen: (String, String) -> Unit,
    onLaunchKnownApp: (String, String) -> Unit,
    onLaunchAndroidAuto: () -> Unit,
    onMediaPrevious: () -> Unit,
    onMediaPlayPause: () -> Unit,
    onMediaNext: () -> Unit,
    onVolumeDown: () -> Unit,
    onVolumeUp: () -> Unit,
    onOpenApps: () -> Unit,
    onOpenSettings: () -> Unit,
    onToggleGridView: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCockpitColors.current
    val wazeName = stringResource(R.string.app_waze)
    val yanosikName = stringResource(R.string.app_yanosik)
    val mapsName = stringResource(R.string.app_google_maps)
    val spotifyName = stringResource(R.string.app_spotify)
    val ytMusicName = stringResource(R.string.app_youtube_music)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        colors.amberPrimary.copy(alpha = 0.14f),
                        colors.surfacePanel,
                        colors.background
                    )
                )
            )
            .testTag("twin_dial_cockpit_root")
    ) {
        // Subtle top curved dashboard visor arch accent (echoing reference image)
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(84.dp)
                .align(Alignment.TopCenter)
        ) {
            val archPath = Path().apply {
                moveTo(size.width * 0.24f, 0f)
                quadraticTo(
                    size.width * 0.50f,
                    size.height * 0.92f,
                    size.width * 0.76f,
                    0f
                )
            }
            drawPath(
                path = archPath,
                brush = Brush.horizontalGradient(
                    listOf(
                        Color.Transparent,
                        colors.bezelSilverMid.copy(alpha = 0.45f),
                        colors.amberPrimary.copy(alpha = 0.65f),
                        colors.bezelSilverMid.copy(alpha = 0.45f),
                        Color.Transparent
                    )
                ),
                style = Stroke(width = 2.dp.toPx())
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // 1. Minimalist Top Bar with Large Readable Clock
            TwinDialTopBar(
                timeText = state.timeText,
                dateText = state.dateText,
                driveMode = state.settings.driveMode,
                hasGpsFix = state.gps.hasFix,
                hasGpsPermission = state.gps.hasPermission,
                batteryPercent = state.device.batteryPercent,
                isCharging = state.device.isCharging,
                nightDimmerEnabled = state.settings.nightDimmerEnabled,
                androidAutoReady = state.resolveAndroidAutoReceiver() != null,
                androidAutoFullscreen = state.settings.androidAutoFullscreen,
                onCycleDriveMode = onCycleDriveMode,
                onToggleNightDimmer = onToggleNightDimmer,
                onRequestLocationPermission = onRequestLocationPermission,
                onLaunchAndroidAuto = onLaunchAndroidAuto,
                onToggleGridView = onToggleGridView,
                onOpenSettings = onOpenSettings
            )

            // 2. Main Symmetrical Horizontal Twin-Dial + Center Road Stage (Always Landscape)
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 2.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Left Circular Music Pod (Spotify & YouTube Music)
                    Box(
                        modifier = Modifier
                            .weight(1.05f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularMusicDialPod(
                            volumePercent = state.device.volumePercent,
                            spotifyInstalled = state.findApp(KnownAutoApps.SPOTIFY) != null,
                            ytMusicInstalled = state.findApp(KnownAutoApps.YOUTUBE_MUSIC) != null,
                            onOpenSpotify = { onLaunchKnownApp(KnownAutoApps.SPOTIFY, spotifyName) },
                            onOpenYouTubeMusic = { onLaunchKnownApp(KnownAutoApps.YOUTUBE_MUSIC, ytMusicName) },
                            onPrevious = onMediaPrevious,
                            onPlayPause = onMediaPlayPause,
                            onNext = onMediaNext,
                            onVolumeDown = onVolumeDown,
                            onVolumeUp = onVolumeUp
                        )
                    }

                    // Center Perspective Road + BMW X3 F25 Silhouette + Status/Weather
                    CenterRoadPerspectiveStage(
                        state = state,
                        onRefreshWeather = onRefreshWeather,
                        onToggleGridView = onToggleGridView,
                        modifier = Modifier
                            .weight(0.95f)
                            .fillMaxHeight()
                    )

                    // Right Circular BMW X3 F25 Speedometer Pod
                    Box(
                        modifier = Modifier
                            .weight(1.05f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularSpeedometerDialPod(
                            displaySpeed = state.gps.displaySpeed(state.settings.speedUnit),
                            maxScale = (state.settings.maxScaleKmh * state.settings.speedUnit.factorFromKmh).toInt().coerceAtLeast(120),
                            unitLabel = stringResource(
                                if (state.settings.speedUnit == SpeedUnit.KMH) R.string.unit_kmh else R.string.unit_mph
                            ),
                            tripDistanceText = String.format(
                                Locale.US,
                                "%.1f %s",
                                state.gps.displayTripDistance(state.settings.speedUnit),
                                if (state.settings.speedUnit == SpeedUnit.KMH) "km" else "mi"
                            ),
                            hasGpsFix = state.gps.hasFix,
                            hasGpsPermission = state.gps.hasPermission,
                            onResetTrip = onResetTrip,
                            onRequestLocationPermission = onRequestLocationPermission
                        )
                    }
                }
            }

            // 3. Sculpted 3-Dome Curved Bottom Arch Dock (Waze | Yanosik | Apps | Maps | Grid/Status)
            SculptedArchBottomDock(
                wazeApp = state.findApp(KnownAutoApps.WAZE),
                yanosikApp = state.findApp(KnownAutoApps.YANOSIK),
                googleMapsApp = state.findApp(KnownAutoApps.GOOGLE_MAPS),
                splitEnabled = state.settings.navSplitScreenEnabled,
                onLaunchWaze = { onLaunchNavSplitScreen(KnownAutoApps.WAZE, wazeName) },
                onLaunchYanosik = { onLaunchNavSplitScreen(KnownAutoApps.YANOSIK, yanosikName) },
                onOpenApps = onOpenApps,
                onLaunchGoogleMaps = { onLaunchNavSplitScreen(KnownAutoApps.GOOGLE_MAPS, mapsName) },
                onOpenGridPanel = onToggleGridView
            )
        }
    }
}

@Composable
private fun TwinDialTopBar(
    timeText: String,
    dateText: String,
    driveMode: DriveMode,
    hasGpsFix: Boolean,
    hasGpsPermission: Boolean,
    batteryPercent: Int,
    isCharging: Boolean,
    nightDimmerEnabled: Boolean,
    androidAutoReady: Boolean,
    androidAutoFullscreen: Boolean,
    onCycleDriveMode: () -> Unit,
    onToggleNightDimmer: () -> Unit,
    onRequestLocationPermission: () -> Unit,
    onLaunchAndroidAuto: () -> Unit,
    onToggleGridView: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val colors = LocalCockpitColors.current
    val modeLabel = when (driveMode) {
        DriveMode.COMFORT -> stringResource(R.string.mode_comfort)
        DriveMode.SPORT -> stringResource(R.string.mode_sport)
        DriveMode.NIGHT -> stringResource(R.string.mode_night)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Left minimal icons (Home / Grid Mode / Drive Mode)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            TopMinimalIconButton(
                icon = Icons.Rounded.Home,
                contentDescription = stringResource(R.string.tile_cockpit),
                tint = colors.tungstenText,
                onClick = onCycleDriveMode,
                modifier = Modifier.testTag("top_home_mode_button")
            )
            TopMinimalIconButton(
                icon = Icons.Rounded.Dashboard,
                contentDescription = stringResource(R.string.tile_vehicle_status),
                tint = colors.amberGlow,
                onClick = onToggleGridView,
                modifier = Modifier.testTag("top_grid_switch_button")
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.amberPrimary.copy(alpha = 0.2f))
                    .border(1.dp, colors.amberPrimary.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
                    .clickable { onCycleDriveMode() }
                    .padding(horizontal = 12.dp, vertical = 7.dp)
                    .testTag("top_drive_mode_chip")
            ) {
                Text(
                    text = "BMW F25 • $modeLabel",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.tungstenText
                )
            }

            // 1-Tap Android Auto Receiver (HUR / AutoKit) Quick-Launch Pill
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        if (androidAutoReady) colors.amberPrimary.copy(alpha = 0.28f)
                        else colors.surfaceElevated
                    )
                    .border(
                        1.dp,
                        if (androidAutoReady) colors.amberPrimary else colors.borderSubtle,
                        RoundedCornerShape(10.dp)
                    )
                    .clickable { onLaunchAndroidAuto() }
                    .padding(horizontal = 11.dp, vertical = 7.dp)
                    .testTag("top_android_auto_button")
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(if (androidAutoReady) colors.gpsOk else colors.amberGlow)
                )
                Icon(
                    imageVector = Icons.Rounded.CastConnected,
                    contentDescription = stringResource(R.string.tile_android_auto),
                    tint = colors.amberGlow,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = if (androidAutoFullscreen) "AA • FULL" else "AA • 50/50",
                    style = MaterialTheme.typography.labelLarge,
                    fontFamily = ChakraPetchFamily,
                    color = colors.tungstenText
                )
            }
        }

        // Right telemetry icons + BIG Readable Digital Clock
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // GPS LED
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(colors.surfaceElevated)
                    .border(
                        1.dp,
                        if (hasGpsFix) colors.gpsOk.copy(alpha = 0.7f) else colors.borderSubtle,
                        CircleShape
                    )
                    .clickable(enabled = !hasGpsPermission) { onRequestLocationPermission() }
                    .testTag("top_gps_button"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (hasGpsFix) Icons.Rounded.GpsFixed else Icons.Rounded.GpsNotFixed,
                    contentDescription = stringResource(R.string.cd_gps_status),
                    tint = if (hasGpsFix) colors.gpsOk else colors.amberGlow,
                    modifier = Modifier.size(18.dp)
                )
            }

            // Battery pill
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.surfaceElevated)
                    .border(1.dp, colors.borderSubtle, RoundedCornerShape(10.dp))
                    .padding(horizontal = 9.dp, vertical = 6.dp)
            ) {
                Icon(
                    imageVector = if (isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                    contentDescription = null,
                    tint = if (isCharging) colors.chargingAmber else colors.tungstenText,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "$batteryPercent%",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.tungstenText
                )
            }

            TopMinimalIconButton(
                icon = if (nightDimmerEnabled) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                contentDescription = stringResource(R.string.cd_night_dimmer),
                tint = if (nightDimmerEnabled) colors.amberGlow else colors.secondaryText,
                onClick = onToggleNightDimmer,
                modifier = Modifier.testTag("top_night_dimmer_button")
            )

            TopMinimalIconButton(
                icon = Icons.Rounded.Settings,
                contentDescription = stringResource(R.string.tile_settings),
                tint = colors.amberPrimary,
                onClick = onOpenSettings,
                modifier = Modifier.testTag("top_settings_button")
            )

            // Large High-Contrast Digital Clock (IVI readable)
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = timeText,
                    fontFamily = ChakraPetchFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 34.sp,
                    lineHeight = 34.sp,
                    color = colors.tungstenText,
                    modifier = Modifier.testTag("twin_dial_clock_text")
                )
                if (dateText.isNotBlank()) {
                    Text(
                        text = dateText,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.amberGlow
                    )
                }
            }
        }
    }
}

@Composable
private fun TopMinimalIconButton(
    icon: ImageVector,
    contentDescription: String,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCockpitColors.current
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(42.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(colors.surfaceElevated)
            .border(1.dp, colors.borderSubtle, RoundedCornerShape(10.dp))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(21.dp)
        )
    }
}

/**
 * Left Circular Pod: Glowing BMW X3 F25 Music Ring with Spotify & YouTube Music quick launch
 * and large center Prev / Play-Pause / Next controls.
 */
@Composable
private fun CircularMusicDialPod(
    volumePercent: Int,
    spotifyInstalled: Boolean,
    ytMusicInstalled: Boolean,
    onOpenSpotify: () -> Unit,
    onOpenYouTubeMusic: () -> Unit,
    onPrevious: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onVolumeDown: () -> Unit,
    onVolumeUp: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCockpitColors.current
    val animatedVol by animateFloatAsState(
        targetValue = (volumePercent / 100f).coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMedium),
        label = "music_dial_volume"
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .testTag("circular_music_dial_pod"),
        contentAlignment = Alignment.Center
    ) {
        val dialSize = min(maxWidth.value, maxHeight.value).dp.coerceIn(170.dp, 310.dp)

        Box(
            modifier = Modifier
                .size(dialSize)
                .aspectRatio(1f),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val diameter = min(size.width, size.height)
                val center = Offset(size.width / 2f, size.height / 2f)
                val outerR = diameter * 0.48f

                // Outer BMW F25 ambient red-orange halo bloom
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            colors.amberPrimary.copy(alpha = 0.24f),
                            colors.amberMuted.copy(alpha = 0.08f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = diameter * 0.50f
                    ),
                    radius = diameter * 0.50f,
                    center = center
                )

                // Dark matte anthracite recessed pod face
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            colors.surfaceElevated,
                            colors.surfacePanel,
                            colors.background
                        ),
                        center = center,
                        radius = outerR
                    ),
                    radius = outerR,
                    center = center
                )

                // Concentric BMW X3 F25 satin-silver outer ring
                drawCircle(
                    brush = Brush.sweepGradient(
                        colors = listOf(
                            colors.bezelSilverDark,
                            colors.bezelSilverLight,
                            colors.bezelSilverMid,
                            colors.bezelSilverDark,
                            colors.bezelSilverLight,
                            colors.bezelSilverDark
                        ),
                        center = center
                    ),
                    radius = outerR,
                    center = center,
                    style = Stroke(width = diameter * 0.024f)
                )

                // Inner subtle concentric technical rings (echoing reference dual-ring glow)
                drawCircle(
                    color = colors.amberPrimary.copy(alpha = 0.30f),
                    radius = outerR * 0.89f,
                    center = center,
                    style = Stroke(width = diameter * 0.008f)
                )
                drawCircle(
                    color = colors.borderSubtle,
                    radius = outerR * 0.72f,
                    center = center,
                    style = Stroke(width = diameter * 0.008f)
                )

                // Top luminous volume / music arc
                val arcR = outerR * 0.82f
                val arcTopLeft = Offset(center.x - arcR, center.y - arcR)
                val arcSize = Size(arcR * 2f, arcR * 2f)
                drawArc(
                    color = colors.gaugeTrack,
                    startAngle = 155f,
                    sweepAngle = 230f,
                    useCenter = false,
                    topLeft = arcTopLeft,
                    size = arcSize,
                    style = Stroke(width = diameter * 0.032f, cap = StrokeCap.Round)
                )
                drawArc(
                    brush = Brush.sweepGradient(
                        colors = listOf(
                            colors.amberMuted,
                            colors.amberPrimary,
                            colors.amberGlow,
                            colors.amberPrimary
                        ),
                        center = center
                    ),
                    startAngle = 155f,
                    sweepAngle = (230f * animatedVol).coerceAtLeast(10f),
                    useCenter = false,
                    topLeft = arcTopLeft,
                    size = arcSize,
                    style = Stroke(width = diameter * 0.034f, cap = StrokeCap.Round)
                )
            }

            // Inside Music Dial: Top Spotify/YT Music pills, Center Prev/Play/Next, Bottom Vol
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(dialSize * 0.14f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top quick launch chips: Spotify | YT Music
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DialMiniPill(
                        label = "SPOTIFY",
                        highlighted = spotifyInstalled,
                        onClick = onOpenSpotify,
                        modifier = Modifier.testTag("dial_spotify_button")
                    )
                    DialMiniPill(
                        label = "YT MUSIC",
                        highlighted = ytMusicInstalled,
                        onClick = onOpenYouTubeMusic,
                        modifier = Modifier.testTag("dial_ytmusic_button")
                    )
                }

                // Center Tactile Transport Cluster (Prev / Play-Pause / Next)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(colors.surfaceElevated)
                            .border(1.dp, colors.borderSubtle, CircleShape)
                            .clickable { onPrevious() }
                            .testTag("dial_media_prev"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SkipPrevious,
                            contentDescription = stringResource(R.string.cd_media_prev),
                            tint = colors.tungstenText,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    listOf(colors.amberGlow, colors.amberPrimary)
                                )
                            )
                            .border(2.dp, colors.bezelSilverLight.copy(alpha = 0.7f), CircleShape)
                            .clickable { onPlayPause() }
                            .testTag("dial_media_play_pause"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = stringResource(R.string.cd_media_play_pause),
                            tint = Color(0xFF0A0B0D),
                            modifier = Modifier.size(36.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(colors.surfaceElevated)
                            .border(1.dp, colors.borderSubtle, CircleShape)
                            .clickable { onNext() }
                            .testTag("dial_media_next"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SkipNext,
                            contentDescription = stringResource(R.string.cd_media_next),
                            tint = colors.tungstenText,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                // Bottom Volume readout & -/+ buttons
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(colors.surfaceElevated)
                            .border(1.dp, colors.borderSubtle, CircleShape)
                            .clickable { onVolumeDown() }
                            .testTag("dial_vol_down"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.VolumeDown,
                            contentDescription = stringResource(R.string.cd_volume_down),
                            tint = colors.tungstenText,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Text(
                        text = "VOL $volumePercent%",
                        style = MaterialTheme.typography.labelMedium,
                        fontFamily = ChakraPetchFamily,
                        color = colors.amberGlow
                    )
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(colors.surfaceElevated)
                            .border(1.dp, colors.amberPrimary.copy(alpha = 0.7f), CircleShape)
                            .clickable { onVolumeUp() }
                            .testTag("dial_vol_up"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = stringResource(R.string.cd_volume_up),
                            tint = colors.amberGlow,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DialMiniPill(
    label: String,
    highlighted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCockpitColors.current
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(
                if (highlighted) colors.amberPrimary.copy(alpha = 0.26f)
                else colors.surfaceElevated
            )
            .border(
                1.dp,
                if (highlighted) colors.amberPrimary else colors.borderSubtle,
                RoundedCornerShape(10.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 9.dp, vertical = 5.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = if (highlighted) colors.tungstenText else colors.amberGlow,
            maxLines = 1
        )
    }
}

/**
 * Center Perspective Road Horizon with custom Canvas BMW X3 F25 rear silhouette
 * (signature glowing L-shaped LED taillights) and Vehicle Status / Live Weather badges.
 */
@Composable
private fun CenterRoadPerspectiveStage(
    state: CockpitUiState,
    onRefreshWeather: () -> Unit,
    onToggleGridView: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCockpitColors.current
    val voltageStr = if (state.device.batteryVoltageMv > 0) {
        String.format(Locale.US, "%.1fV", state.device.batteryVoltageMv / 1000f)
    } else "${state.device.batteryPercent}%"
    val weatherStr = state.weather.temperatureC?.let {
        String.format(Locale.US, "%.0f°C", it)
    } ?: "--°C"

    Column(
        modifier = modifier
            .padding(vertical = 8.dp)
            .testTag("center_road_stage"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Top live Weather & Vehicle telemetry compact row
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.surfaceElevated)
                    .border(1.dp, colors.borderSubtle, RoundedCornerShape(12.dp))
                    .clickable { onRefreshWeather() }
                    .padding(horizontal = 10.dp, vertical = 6.dp)
                    .testTag("center_weather_pill")
            ) {
                Icon(
                    imageVector = Icons.Rounded.WbCloudy,
                    contentDescription = stringResource(R.string.tile_weather),
                    tint = colors.amberGlow,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    text = weatherStr,
                    style = MaterialTheme.typography.labelLarge,
                    fontFamily = ChakraPetchFamily,
                    color = colors.tungstenText
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.surfaceElevated)
                    .border(1.dp, colors.amberPrimary.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                    .clickable { onToggleGridView() }
                    .padding(horizontal = 10.dp, vertical = 6.dp)
                    .testTag("center_vehicle_status_pill")
            ) {
                Icon(
                    imageVector = Icons.Rounded.DirectionsCar,
                    contentDescription = stringResource(R.string.tile_vehicle_status),
                    tint = colors.amberPrimary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    text = voltageStr,
                    style = MaterialTheme.typography.labelLarge,
                    fontFamily = ChakraPetchFamily,
                    color = colors.tungstenText
                )
            }
        }

        // Perspective Highway & BMW X3 F25 Rear Silhouette Canvas
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clickable { onToggleGridView() },
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val horizonY = h * 0.24f
                val carCenterX = w * 0.50f
                val carBaseY = h * 0.72f

                // Horizon curved ambient arch glow
                val horizonPath = Path().apply {
                    moveTo(0f, horizonY + h * 0.14f)
                    quadraticTo(w * 0.5f, horizonY - h * 0.10f, w, horizonY + h * 0.14f)
                }
                drawPath(
                    path = horizonPath,
                    brush = Brush.horizontalGradient(
                        listOf(
                            Color.Transparent,
                            colors.amberPrimary.copy(alpha = 0.55f),
                            colors.amberGlow.copy(alpha = 0.75f),
                            colors.amberPrimary.copy(alpha = 0.55f),
                            Color.Transparent
                        )
                    ),
                    style = Stroke(width = 2.dp.toPx())
                )

                // Soft horizon red-orange bloom
                drawOval(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            colors.amberPrimary.copy(alpha = 0.22f),
                            Color.Transparent
                        ),
                        center = Offset(carCenterX, horizonY + h * 0.12f),
                        radius = w * 0.55f
                    ),
                    topLeft = Offset(0f, horizonY - h * 0.15f),
                    size = Size(w, h * 0.55f)
                )

                // Receding perspective highway edge lines
                val leftTop = Offset(w * 0.34f, horizonY + h * 0.06f)
                val leftBottom = Offset(w * 0.06f, h * 0.96f)
                val rightTop = Offset(w * 0.66f, horizonY + h * 0.06f)
                val rightBottom = Offset(w * 0.94f, h * 0.96f)

                drawLine(
                    brush = Brush.verticalGradient(
                        listOf(Color.Transparent, colors.amberPrimary.copy(alpha = 0.65f), colors.bezelSilverMid.copy(alpha = 0.4f))
                    ),
                    start = leftTop,
                    end = leftBottom,
                    strokeWidth = 2.dp.toPx()
                )
                drawLine(
                    brush = Brush.verticalGradient(
                        listOf(Color.Transparent, colors.amberPrimary.copy(alpha = 0.65f), colors.bezelSilverMid.copy(alpha = 0.4f))
                    ),
                    start = rightTop,
                    end = rightBottom,
                    strokeWidth = 2.dp.toPx()
                )

                // Center receding highway dash markers
                val dashSteps = 5
                for (i in 0 until dashSteps) {
                    val t0 = i.toFloat() / dashSteps.toFloat()
                    val yStart = horizonY + h * 0.04f + (carBaseY - h * 0.26f - horizonY) * t0
                    val dashLen = (6f + i * 3.5f).dp.toPx()
                    val dashWidth = (2.5f + i * 0.9f).dp.toPx()
                    drawLine(
                        color = colors.amberGlow.copy(alpha = 0.25f + t0 * 0.55f),
                        start = Offset(carCenterX, yStart),
                        end = Offset(carCenterX, yStart + dashLen),
                        strokeWidth = dashWidth,
                        cap = StrokeCap.Round
                    )
                }

                // BMW X3 (F25) SUV Rear Silhouette
                val carW = min(w * 0.62f, h * 0.72f)
                val carH = carW * 0.58f
                val leftX = carCenterX - carW / 2f
                val rightX = carCenterX + carW / 2f
                val topY = carBaseY - carH

                // Floor reflection glow under tires
                drawOval(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            colors.amberPrimary.copy(alpha = 0.35f),
                            Color.Transparent
                        ),
                        center = Offset(carCenterX, carBaseY + carH * 0.08f),
                        radius = carW * 0.62f
                    ),
                    topLeft = Offset(leftX - carW * 0.1f, carBaseY - carH * 0.05f),
                    size = Size(carW * 1.2f, carH * 0.32f)
                )

                // Left & Right Rear Tires
                val tireW = carW * 0.18f
                val tireH = carH * 0.24f
                drawRoundRect(
                    color = Color(0xFF07080A),
                    topLeft = Offset(leftX + carW * 0.04f, carBaseY - tireH * 0.72f),
                    size = Size(tireW, tireH),
                    cornerRadius = CornerRadius(6f, 6f)
                )
                drawRoundRect(
                    color = Color(0xFF07080A),
                    topLeft = Offset(rightX - carW * 0.04f - tireW, carBaseY - tireH * 0.72f),
                    size = Size(tireW, tireH),
                    cornerRadius = CornerRadius(6f, 6f)
                )

                // Sculpted SUV Body Silhouette (F25 shoulders & roofline)
                val bodyPath = Path().apply {
                    moveTo(leftX + carW * 0.05f, carBaseY - carH * 0.12f)
                    lineTo(leftX + carW * 0.04f, topY + carH * 0.44f)
                    lineTo(leftX + carW * 0.16f, topY + carH * 0.08f)
                    quadraticTo(carCenterX, topY - carH * 0.04f, rightX - carW * 0.16f, topY + carH * 0.08f)
                    lineTo(rightX - carW * 0.04f, topY + carH * 0.44f)
                    lineTo(rightX - carW * 0.05f, carBaseY - carH * 0.12f)
                    close()
                }
                drawPath(
                    path = bodyPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            colors.bezelSilverDark,
                            Color(0xFF1A1D22),
                            Color(0xFF0D0F12)
                        ),
                        startY = topY,
                        endY = carBaseY
                    )
                )
                drawPath(
                    path = bodyPath,
                    color = colors.bezelSilverMid.copy(alpha = 0.65f),
                    style = Stroke(width = 1.6.dp.toPx())
                )

                // Rear Windshield Glass
                val glassPath = Path().apply {
                    moveTo(leftX + carW * 0.16f, topY + carH * 0.40f)
                    lineTo(leftX + carW * 0.22f, topY + carH * 0.14f)
                    lineTo(rightX - carW * 0.22f, topY + carH * 0.14f)
                    lineTo(rightX - carW * 0.16f, topY + carH * 0.40f)
                    close()
                }
                drawPath(
                    path = glassPath,
                    brush = Brush.verticalGradient(
                        listOf(Color(0xFF2B3038), Color(0xFF101317))
                    )
                )

                // Iconic BMW X3 F25 Glowing L-Shaped Red-Orange LED Taillights
                val tailY = topY + carH * 0.49f
                val tailH = carH * 0.14f
                val tailW = carW * 0.24f

                // Left L-shape taillight + bloom
                drawRoundRect(
                    color = colors.amberPrimary.copy(alpha = 0.45f),
                    topLeft = Offset(leftX + carW * 0.04f, tailY - 4f),
                    size = Size(tailW + 8f, tailH + 8f),
                    cornerRadius = CornerRadius(8f, 8f)
                )
                drawRoundRect(
                    brush = Brush.horizontalGradient(listOf(colors.redline, colors.amberGlow)),
                    topLeft = Offset(leftX + carW * 0.07f, tailY),
                    size = Size(tailW, tailH),
                    cornerRadius = CornerRadius(4f, 4f)
                )

                // Right L-shape taillight + bloom
                drawRoundRect(
                    color = colors.amberPrimary.copy(alpha = 0.45f),
                    topLeft = Offset(rightX - carW * 0.04f - tailW - 8f, tailY - 4f),
                    size = Size(tailW + 8f, tailH + 8f),
                    cornerRadius = CornerRadius(8f, 8f)
                )
                drawRoundRect(
                    brush = Brush.horizontalGradient(listOf(colors.amberGlow, colors.redline)),
                    topLeft = Offset(rightX - carW * 0.07f - tailW, tailY),
                    size = Size(tailW, tailH),
                    cornerRadius = CornerRadius(4f, 4f)
                )

                // License plate recess & dual subtle F25 satin diffuser line
                drawRoundRect(
                    color = colors.bezelSilverDark.copy(alpha = 0.7f),
                    topLeft = Offset(carCenterX - carW * 0.11f, tailY + tailH * 0.2f),
                    size = Size(carW * 0.22f, tailH * 0.9f),
                    cornerRadius = CornerRadius(3f, 3f),
                    style = Stroke(width = 1.dp.toPx())
                )
                drawLine(
                    color = colors.bezelSilverLight.copy(alpha = 0.5f),
                    start = Offset(leftX + carW * 0.18f, carBaseY - carH * 0.14f),
                    end = Offset(rightX - carW * 0.18f, carBaseY - carH * 0.14f),
                    strokeWidth = 1.5.dp.toPx()
                )
            }
        }

        // Bottom F25 OBC Live Trip Computer Strip (Distance Traveled + GPS ETA — tap for full Trip Computer tile)
        val unitSuffix = if (state.settings.speedUnit == SpeedUnit.KMH) "km" else "mi"
        val tripDistStr = String.format(
            Locale.US,
            "%.1f %s",
            state.gps.displayTripDistance(state.settings.speedUnit),
            unitSuffix
        )
        val etaStr = formatEtaDuration(state.estimatedMinutesToDestination())
        val etaClockSuffix = state.etaArrivalClockText?.let { " ($it)" } ?: ""

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(colors.surfaceElevated)
                .border(1.dp, colors.amberPrimary.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                .clickable { onToggleGridView() }
                .padding(horizontal = 12.dp, vertical = 6.dp)
                .testTag("center_trip_eta_pill")
        ) {
            Text(
                text = "TRIP $tripDistStr",
                style = MaterialTheme.typography.labelMedium,
                fontFamily = ChakraPetchFamily,
                color = colors.tungstenText,
                maxLines = 1
            )
            Text(
                text = "•",
                style = MaterialTheme.typography.labelMedium,
                color = colors.amberPrimary
            )
            Text(
                text = "ETA $etaStr$etaClockSuffix",
                style = MaterialTheme.typography.labelMedium,
                fontFamily = ChakraPetchFamily,
                color = colors.amberGlow,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Right Circular Pod: BMW X3 F25 Concentric Speedometer Ring matching the Left Music Pod.
 */
@Composable
private fun CircularSpeedometerDialPod(
    displaySpeed: Int,
    maxScale: Int,
    unitLabel: String,
    tripDistanceText: String,
    hasGpsFix: Boolean,
    hasGpsPermission: Boolean,
    onResetTrip: () -> Unit,
    onRequestLocationPermission: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCockpitColors.current
    val targetFraction = (displaySpeed.toFloat() / maxScale.toFloat()).coerceIn(0f, 1f)
    val animatedFraction by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessLow),
        label = "twin_speed_arc"
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .testTag("circular_speedometer_dial_pod"),
        contentAlignment = Alignment.Center
    ) {
        val dialSize = min(maxWidth.value, maxHeight.value).dp.coerceIn(170.dp, 310.dp)

        Box(
            modifier = Modifier
                .size(dialSize)
                .aspectRatio(1f)
                .clip(CircleShape)
                .clickable {
                    if (!hasGpsPermission) onRequestLocationPermission() else onResetTrip()
                },
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val diameter = min(size.width, size.height)
                val center = Offset(size.width / 2f, size.height / 2f)
                val outerR = diameter * 0.48f
                val startAngle = 135f
                val sweepTotal = 270f

                // Outer BMW F25 ambient red-orange bloom
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            colors.amberPrimary.copy(alpha = 0.26f),
                            colors.amberMuted.copy(alpha = 0.08f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = diameter * 0.50f
                    ),
                    radius = diameter * 0.50f,
                    center = center
                )

                // Dark matte anthracite dial face
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            colors.surfaceElevated,
                            colors.surfacePanel,
                            colors.background
                        ),
                        center = center,
                        radius = outerR
                    ),
                    radius = outerR,
                    center = center
                )

                // Brushed satin-silver BMW F25 bezel ring
                drawCircle(
                    brush = Brush.sweepGradient(
                        colors = listOf(
                            colors.bezelSilverDark,
                            colors.bezelSilverLight,
                            colors.bezelSilverMid,
                            colors.bezelSilverDark,
                            colors.bezelSilverLight,
                            colors.bezelSilverDark
                        ),
                        center = center
                    ),
                    radius = outerR,
                    center = center,
                    style = Stroke(width = diameter * 0.026f)
                )

                // Inner subtle ring
                drawCircle(
                    color = colors.borderSubtle,
                    radius = outerR * 0.70f,
                    center = center,
                    style = Stroke(width = diameter * 0.008f)
                )

                // Track & Active Luminous BMW F25 Speed Arc
                val arcR = outerR * 0.83f
                val arcTopLeft = Offset(center.x - arcR, center.y - arcR)
                val arcSize = Size(arcR * 2f, arcR * 2f)

                drawArc(
                    color = colors.gaugeTrack,
                    startAngle = startAngle,
                    sweepAngle = sweepTotal,
                    useCenter = false,
                    topLeft = arcTopLeft,
                    size = arcSize,
                    style = Stroke(width = diameter * 0.040f, cap = StrokeCap.Round)
                )

                // Redline accent arc
                drawArc(
                    color = colors.redline.copy(alpha = 0.45f),
                    startAngle = startAngle + sweepTotal * 0.80f,
                    sweepAngle = sweepTotal * 0.20f,
                    useCenter = false,
                    topLeft = arcTopLeft,
                    size = arcSize,
                    style = Stroke(width = diameter * 0.018f, cap = StrokeCap.Butt)
                )

                // Active speed luminous sweep
                drawArc(
                    brush = Brush.sweepGradient(
                        colors = listOf(
                            colors.amberMuted,
                            colors.amberPrimary,
                            colors.amberGlow,
                            if (animatedFraction > 0.80f) colors.redline else colors.amberPrimary
                        ),
                        center = center
                    ),
                    startAngle = startAngle,
                    sweepAngle = (sweepTotal * animatedFraction).coerceAtLeast(4f),
                    useCenter = false,
                    topLeft = arcTopLeft,
                    size = arcSize,
                    style = Stroke(width = diameter * 0.044f, cap = StrokeCap.Round)
                )

                // Crisp BMW F25 radial ticks
                val totalTicks = 52
                for (i in 0..totalTicks) {
                    val t = i.toFloat() / totalTicks.toFloat()
                    val rad = (startAngle + sweepTotal * t) * PI / 180.0
                    val isMajor = i % 4 == 0
                    val rOuter = outerR * 0.92f
                    val rInner = outerR * if (isMajor) 0.82f else 0.87f
                    val p0 = Offset(center.x + (rInner * cos(rad)).toFloat(), center.y + (rInner * sin(rad)).toFloat())
                    val p1 = Offset(center.x + (rOuter * cos(rad)).toFloat(), center.y + (rOuter * sin(rad)).toFloat())
                    val color = when {
                        t >= 0.80f -> colors.redline.copy(alpha = 0.75f)
                        t <= animatedFraction + 0.005f -> colors.amberGlow
                        isMajor -> colors.amberPrimary
                        else -> colors.amberPrimary.copy(alpha = 0.45f)
                    }
                    drawLine(
                        color = color,
                        start = p0,
                        end = p1,
                        strokeWidth = if (isMajor) diameter * 0.012f else diameter * 0.005f,
                        cap = StrokeCap.Round
                    )
                }

                // Glowing BMW X3 F25 real-time GPS needle pointer
                val needleRad = (startAngle + sweepTotal * animatedFraction) * PI / 180.0
                val needleStart = Offset(
                    x = center.x + (outerR * 0.56f * cos(needleRad)).toFloat(),
                    y = center.y + (outerR * 0.56f * sin(needleRad)).toFloat()
                )
                val needleTip = Offset(
                    x = center.x + (outerR * 0.80f * cos(needleRad)).toFloat(),
                    y = center.y + (outerR * 0.80f * sin(needleRad)).toFloat()
                )
                drawLine(
                    color = colors.amberPrimary.copy(alpha = 0.55f),
                    start = needleStart,
                    end = needleTip,
                    strokeWidth = diameter * 0.036f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = colors.amberGlow,
                    start = needleStart,
                    end = needleTip,
                    strokeWidth = diameter * 0.015f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = colors.tungstenText.copy(alpha = 0.9f),
                    start = needleStart,
                    end = needleTip,
                    strokeWidth = diameter * 0.005f,
                    cap = StrokeCap.Round
                )
            }

            // Center giant crisp digital speedometer readout
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = displaySpeed.toString(),
                    fontFamily = ChakraPetchFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (dialSize < 220.dp) 44.sp else 58.sp,
                    lineHeight = if (dialSize < 220.dp) 46.sp else 60.sp,
                    color = colors.tungstenText,
                    modifier = Modifier.testTag("twin_speed_value_text")
                )
                Text(
                    text = unitLabel,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.amberPrimary
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = if (!hasGpsPermission) {
                        stringResource(R.string.gps_no_permission)
                    } else if (hasGpsFix) {
                        "TRIP $tripDistanceText"
                    } else {
                        "0 – $maxScale"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (!hasGpsPermission) colors.amberGlow else colors.secondaryText
                )
            }
        }
    }
}

/**
 * Signature 3-Dome Curved Bottom Arch Dock inspired by the uploaded reference image,
 * styled in BMW X3 F25 anthracite & satin-silver with 5 oversized IVI medallions:
 * Waze (Split) | Yanosik (Split) | Apps | Google Maps (Split) | Grid / Status
 */
@Composable
private fun SculptedArchBottomDock(
    wazeApp: InstalledApp?,
    yanosikApp: InstalledApp?,
    googleMapsApp: InstalledApp?,
    splitEnabled: Boolean,
    onLaunchWaze: () -> Unit,
    onLaunchYanosik: () -> Unit,
    onOpenApps: () -> Unit,
    onLaunchGoogleMaps: () -> Unit,
    onOpenGridPanel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCockpitColors.current

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .height(92.dp)
            .testTag("sculpted_arch_bottom_dock")
    ) {
        // Sculpted 3-Dome Arch Background Canvas (left arch, raised center arch, right arch)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Left small dome
            val leftArch = Path().apply {
                moveTo(0f, h)
                lineTo(0f, h * 0.28f)
                quadraticTo(w * 0.11f, -h * 0.04f, w * 0.22f, h * 0.34f)
                lineTo(w * 0.22f, h)
                close()
            }
            // Right small dome
            val rightArch = Path().apply {
                moveTo(w * 0.78f, h)
                lineTo(w * 0.78f, h * 0.34f)
                quadraticTo(w * 0.89f, -h * 0.04f, w, h * 0.28f)
                lineTo(w, h)
                close()
            }
            // Center grand raised dome
            val centerArch = Path().apply {
                moveTo(w * 0.18f, h)
                lineTo(w * 0.18f, h * 0.44f)
                quadraticTo(w * 0.50f, -h * 0.16f, w * 0.82f, h * 0.44f)
                lineTo(w * 0.82f, h)
                close()
            }

            val fillBrush = Brush.verticalGradient(
                listOf(colors.surfaceElevated, colors.background)
            )
            val rimBrush = Brush.horizontalGradient(
                listOf(
                    colors.bezelSilverDark,
                    colors.bezelSilverLight.copy(alpha = 0.85f),
                    colors.amberPrimary.copy(alpha = 0.75f),
                    colors.bezelSilverLight.copy(alpha = 0.85f),
                    colors.bezelSilverDark
                )
            )

            drawPath(leftArch, fillBrush)
            drawPath(rightArch, fillBrush)
            drawPath(centerArch, fillBrush)

            // Crisp metallic hairline rims along top of arches
            val leftRim = Path().apply {
                moveTo(0f, h * 0.28f)
                quadraticTo(w * 0.11f, -h * 0.04f, w * 0.22f, h * 0.34f)
            }
            val rightRim = Path().apply {
                moveTo(w * 0.78f, h * 0.34f)
                quadraticTo(w * 0.89f, -h * 0.04f, w, h * 0.28f)
            }
            val centerRim = Path().apply {
                moveTo(w * 0.18f, h * 0.44f)
                quadraticTo(w * 0.50f, -h * 0.16f, w * 0.82f, h * 0.44f)
            }
            drawPath(leftRim, rimBrush, style = Stroke(width = 1.6.dp.toPx()))
            drawPath(rightRim, rimBrush, style = Stroke(width = 1.6.dp.toPx()))
            drawPath(centerRim, rimBrush, style = Stroke(width = 2.dp.toPx()))
        }

        // 5 Oversized IVI Medallion Buttons positioned symmetrically along the 3-dome arch
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp, vertical = 6.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            ArchDockMedallion(
                label = stringResource(R.string.app_waze),
                subTag = if (splitEnabled) "50/50" else null,
                fallbackIcon = Icons.Rounded.Navigation,
                installedApp = wazeApp,
                isCenterHero = false,
                onClick = onLaunchWaze,
                modifier = Modifier
                    .weight(1f)
                    .testTag("arch_dock_waze")
            )
            ArchDockMedallion(
                label = stringResource(R.string.app_yanosik),
                subTag = if (splitEnabled) "50/50" else null,
                fallbackIcon = Icons.Rounded.Radar,
                installedApp = yanosikApp,
                isCenterHero = false,
                onClick = onLaunchYanosik,
                modifier = Modifier
                    .weight(1f)
                    .testTag("arch_dock_yanosik")
            )
            ArchDockMedallion(
                label = stringResource(R.string.tile_apps),
                subTag = null,
                fallbackIcon = Icons.Rounded.Apps,
                installedApp = null,
                isCenterHero = true,
                onClick = onOpenApps,
                modifier = Modifier
                    .weight(1.1f)
                    .testTag("arch_dock_apps")
            )
            ArchDockMedallion(
                label = stringResource(R.string.app_google_maps),
                subTag = if (splitEnabled) "50/50" else null,
                fallbackIcon = Icons.Rounded.Map,
                installedApp = googleMapsApp,
                isCenterHero = false,
                onClick = onLaunchGoogleMaps,
                modifier = Modifier
                    .weight(1f)
                    .testTag("arch_dock_maps")
            )
            ArchDockMedallion(
                label = "Kafelki",
                subTag = null,
                fallbackIcon = Icons.Rounded.Dashboard,
                installedApp = null,
                isCenterHero = false,
                onClick = onOpenGridPanel,
                modifier = Modifier
                    .weight(1f)
                    .testTag("arch_dock_grid")
            )
        }
    }
}

@Composable
private fun ArchDockMedallion(
    label: String,
    subTag: String?,
    fallbackIcon: ImageVector,
    installedApp: InstalledApp?,
    isCenterHero: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCockpitColors.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Bottom
    ) {
        Box(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .size(if (isCenterHero) 54.dp else 48.dp)
                .clip(CircleShape)
                .background(
                    if (isCenterHero) {
                        Brush.radialGradient(listOf(colors.amberGlow, colors.amberPrimary))
                    } else {
                        Brush.verticalGradient(listOf(colors.surfaceElevated, colors.background))
                    }
                )
                .border(
                    width = if (isCenterHero) 2.dp else 1.5.dp,
                    color = if (isCenterHero) colors.bezelSilverLight else colors.amberPrimary.copy(alpha = 0.75f),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (installedApp?.icon != null) {
                Image(
                    bitmap = installedApp.icon,
                    contentDescription = label,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                )
            } else {
                Icon(
                    imageVector = fallbackIcon,
                    contentDescription = label,
                    tint = if (isCenterHero) Color(0xFF0A0B0D) else colors.tungstenText,
                    modifier = Modifier.size(if (isCenterHero) 28.dp else 24.dp)
                )
            }
        }
        Spacer(Modifier.height(3.dp))
        Text(
            text = if (subTag != null) "$label • $subTag" else label,
            style = MaterialTheme.typography.labelSmall,
            color = if (isCenterHero) colors.amberGlow else colors.tungstenText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
