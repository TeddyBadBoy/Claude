package com.bmw.carlauncher.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeDown
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Splitscreen
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bmw.carlauncher.model.DeviceTelemetry
import com.bmw.carlauncher.model.DriveMode
import com.bmw.carlauncher.model.InstalledApp
import com.bmw.carlauncher.theme.ChakraPetchFamily
import com.bmw.carlauncher.theme.LocalCockpitColors
import com.example.R

/**
 * Large, high-contrast In-Vehicle Infotainment (IVI) clock card designed for
 * instant glanceability on Samsung Galaxy Tab A11 (8.7", 1340x800).
 */
@Composable
fun GiantIviClockCard(
    timeText: String,
    dateText: String,
    driveMode: DriveMode,
    nightDimmerEnabled: Boolean,
    onCycleDriveMode: () -> Unit,
    onToggleNightDimmer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCockpitColors.current
    val modeLabel = when (driveMode) {
        DriveMode.COMFORT -> stringResource(R.string.mode_comfort)
        DriveMode.SPORT -> stringResource(R.string.mode_sport)
        DriveMode.NIGHT -> stringResource(R.string.mode_night)
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .testTag("ivi_giant_clock_card"),
        shape = RoundedCornerShape(20.dp),
        color = colors.surfacePanel,
        border = BorderStroke(1.5.dp, colors.borderSubtle)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            colors.amberPrimary.copy(alpha = 0.14f),
                            Color.Transparent
                        )
                    )
                )
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = timeText,
                    fontFamily = ChakraPetchFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 54.sp,
                    lineHeight = 56.sp,
                    letterSpacing = (-1.0).sp,
                    color = colors.tungstenText,
                    maxLines = 1,
                    modifier = Modifier.testTag("ivi_giant_clock_text")
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = dateText.ifBlank { stringResource(R.string.ivi_clock_label) },
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.amberGlow,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // High-contrast Drive Mode pill (>= 48dp touch target)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .height(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.amberPrimary.copy(alpha = 0.24f))
                        .border(1.5.dp, colors.amberPrimary, RoundedCornerShape(12.dp))
                        .clickable { onCycleDriveMode() }
                        .padding(horizontal = 12.dp)
                        .testTag("clock_drive_mode_button")
                ) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(if (driveMode == DriveMode.SPORT) colors.redline else colors.amberGlow)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = modeLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.tungstenText
                    )
                }

                // Night Dimmer quick toggle
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .height(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (nightDimmerEnabled) colors.amberPrimary.copy(alpha = 0.28f)
                            else colors.surfaceElevated
                        )
                        .border(
                            1.dp,
                            if (nightDimmerEnabled) colors.amberPrimary else colors.borderSubtle,
                            RoundedCornerShape(12.dp)
                        )
                        .clickable { onToggleNightDimmer() }
                        .padding(horizontal = 12.dp)
                        .testTag("clock_night_dimmer_button")
                ) {
                    Icon(
                        imageVector = if (nightDimmerEnabled) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                        contentDescription = stringResource(R.string.cd_night_dimmer),
                        tint = if (nightDimmerEnabled) colors.amberGlow else colors.secondaryText,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.mode_night),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (nightDimmerEnabled) colors.tungstenText else colors.secondaryText
                    )
                }
            }
        }
    }
}

/**
 * Dedicated In-Vehicle Infotainment Navigation Shortcuts Panel for
 * Waze, Yanosik, and Google Maps with oversized >=68dp tactile buttons.
 */
@Composable
fun NavigationShortcutsPanel(
    wazeApp: InstalledApp?,
    yanosikApp: InstalledApp?,
    googleMapsApp: InstalledApp?,
    splitScreenEnabled: Boolean = true,
    onLaunchWaze: () -> Unit,
    onLaunchYanosik: () -> Unit,
    onLaunchGoogleMaps: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCockpitColors.current

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .testTag("navigation_shortcuts_panel"),
        shape = RoundedCornerShape(20.dp),
        color = colors.surfacePanel,
        border = BorderStroke(1.5.dp, colors.borderSubtle)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Navigation,
                        contentDescription = null,
                        tint = colors.amberPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.nav_panel_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.amberPrimary
                    )
                }
                if (splitScreenEnabled) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(colors.amberPrimary.copy(alpha = 0.2f))
                            .border(1.dp, colors.amberPrimary.copy(alpha = 0.7f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                            .testTag("nav_split_badge")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Splitscreen,
                            contentDescription = null,
                            tint = colors.amberGlow,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.badge_split_50_50),
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.amberGlow
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                IviNavShortcutButton(
                    title = stringResource(R.string.app_waze),
                    fallbackIcon = Icons.Rounded.Navigation,
                    installedApp = wazeApp,
                    onClick = onLaunchWaze,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("nav_shortcut_waze")
                )
                IviNavShortcutButton(
                    title = stringResource(R.string.app_yanosik),
                    fallbackIcon = Icons.Rounded.Radar,
                    installedApp = yanosikApp,
                    onClick = onLaunchYanosik,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("nav_shortcut_yanosik")
                )
                IviNavShortcutButton(
                    title = stringResource(R.string.app_google_maps),
                    fallbackIcon = Icons.Rounded.Map,
                    installedApp = googleMapsApp,
                    onClick = onLaunchGoogleMaps,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("nav_shortcut_google_maps")
                )
            }
        }
    }
}

@Composable
private fun IviNavShortcutButton(
    title: String,
    fallbackIcon: ImageVector,
    installedApp: InstalledApp?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCockpitColors.current
    val isReady = installedApp != null

    Row(
        modifier = modifier
            .height(66.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.verticalGradient(
                    listOf(
                        colors.amberPrimary.copy(alpha = if (isReady) 0.22f else 0.10f),
                        colors.surfaceElevated
                    )
                )
            )
            .border(
                width = 1.5.dp,
                color = if (isReady) colors.amberPrimary else colors.borderSubtle,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(colors.background.copy(alpha = 0.7f))
                .border(1.dp, colors.amberPrimary.copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            if (installedApp?.icon != null) {
                Image(
                    bitmap = installedApp.icon,
                    contentDescription = title,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(8.dp))
                )
            } else {
                Icon(
                    imageVector = fallbackIcon,
                    contentDescription = title,
                    tint = colors.amberGlow,
                    modifier = Modifier.size(26.dp)
                )
            }
        }

        Spacer(Modifier.width(10.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.tungstenText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(if (isReady) colors.gpsOk else colors.amberMuted)
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    text = stringResource(if (isReady) R.string.status_ready else R.string.status_not_installed),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isReady) colors.amberGlow else colors.secondaryText,
                    maxLines = 1
                )
            }
        }
    }
}

/**
 * BMW Amber rounded-corner Grid tile dedicated to Spotify with oversized IVI media transport buttons.
 */
@Composable
fun SpotifyGridTile(
    spotifyApp: InstalledApp?,
    onOpenSpotify: () -> Unit,
    onPrevious: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCockpitColors.current
    val isInstalled = spotifyApp != null

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .testTag("spotify_grid_tile"),
        shape = RoundedCornerShape(20.dp),
        color = colors.surfacePanel,
        border = BorderStroke(1.5.dp, if (isInstalled) colors.amberPrimary.copy(alpha = 0.7f) else colors.borderSubtle)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            colors.amberPrimary.copy(alpha = 0.14f),
                            Color.Transparent
                        )
                    )
                )
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Clickable app launcher header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onOpenSpotify() }
                    .padding(vertical = 2.dp)
                    .testTag("spotify_launch_button"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.amberPrimary.copy(alpha = 0.22f))
                            .border(1.5.dp, colors.amberPrimary, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (spotifyApp?.icon != null) {
                            Image(
                                bitmap = spotifyApp.icon,
                                contentDescription = stringResource(R.string.app_spotify),
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(8.dp))
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.GraphicEq,
                                contentDescription = stringResource(R.string.app_spotify),
                                tint = colors.amberGlow,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.app_spotify),
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.tungstenText,
                            maxLines = 1
                        )
                        Text(
                            text = stringResource(R.string.tile_spotify_subtitle),
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.amberPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(colors.amberPrimary)
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.action_open_app),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0A0705)
                    )
                }
            }

            // Large glove-friendly IVI transport controls (>= 54dp)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IviTransportKey(
                    icon = Icons.Rounded.SkipPrevious,
                    contentDescription = stringResource(R.string.cd_media_prev),
                    isPrimary = false,
                    onClick = onPrevious,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("spotify_prev_button")
                )
                IviTransportKey(
                    icon = Icons.Rounded.PlayArrow,
                    contentDescription = stringResource(R.string.cd_media_play_pause),
                    isPrimary = true,
                    onClick = onPlayPause,
                    modifier = Modifier
                        .weight(1.3f)
                        .testTag("spotify_play_pause_button")
                )
                IviTransportKey(
                    icon = Icons.Rounded.SkipNext,
                    contentDescription = stringResource(R.string.cd_media_next),
                    isPrimary = false,
                    onClick = onNext,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("spotify_next_button")
                )
            }
        }
    }
}

/**
 * BMW Amber rounded-corner Grid tile dedicated to YouTube Music with live AudioManager volume controls.
 */
@Composable
fun YouTubeMusicGridTile(
    ytMusicApp: InstalledApp?,
    device: DeviceTelemetry,
    onOpenYouTubeMusic: () -> Unit,
    onVolumeDown: () -> Unit,
    onVolumeUp: () -> Unit,
    onVolumeMute: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCockpitColors.current
    val isInstalled = ytMusicApp != null

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .testTag("youtube_music_grid_tile"),
        shape = RoundedCornerShape(20.dp),
        color = colors.surfacePanel,
        border = BorderStroke(1.5.dp, if (isInstalled) colors.amberPrimary.copy(alpha = 0.7f) else colors.borderSubtle)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            colors.amberMuted.copy(alpha = 0.20f),
                            Color.Transparent
                        )
                    )
                )
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Clickable header launching YouTube Music
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onOpenYouTubeMusic() }
                    .padding(vertical = 2.dp)
                    .testTag("ytmusic_launch_button"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.amberMuted.copy(alpha = 0.35f))
                            .border(1.5.dp, colors.amberGlow, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (ytMusicApp?.icon != null) {
                            Image(
                                bitmap = ytMusicApp.icon,
                                contentDescription = stringResource(R.string.app_youtube_music),
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(8.dp))
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.PlayCircle,
                                contentDescription = stringResource(R.string.app_youtube_music),
                                tint = colors.amberGlow,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.app_youtube_music),
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.tungstenText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = stringResource(R.string.tile_ytmusic_subtitle),
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.amberPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(colors.surfaceElevated)
                        .border(1.5.dp, colors.amberPrimary, RoundedCornerShape(10.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.action_open_app),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.amberGlow
                    )
                }
            }

            // Large IVI Audio Volume Controls
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.MusicNote,
                            contentDescription = null,
                            tint = colors.amberPrimary,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "GŁOŚNOŚĆ SYSTEMU",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.secondaryText
                        )
                    }
                    Text(
                        text = if (device.isMuted) "WYCISZONO" else "${device.volumePercent}%",
                        style = MaterialTheme.typography.labelLarge,
                        fontFamily = ChakraPetchFamily,
                        color = if (device.isMuted) colors.redline else colors.tungstenText
                    )
                }

                LinearProgressIndicator(
                    progress = { device.volumePercent / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = if (device.isMuted) colors.amberMuted else colors.amberPrimary,
                    trackColor = colors.gaugeTrack
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.surfaceElevated)
                            .border(
                                1.5.dp,
                                if (device.isMuted) colors.redline else colors.borderSubtle,
                                RoundedCornerShape(12.dp)
                            )
                            .clickable { onVolumeMute() }
                            .testTag("ytmusic_mute_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.VolumeOff,
                            contentDescription = stringResource(R.string.cd_volume_mute),
                            tint = if (device.isMuted) colors.redline else colors.secondaryText,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .weight(1.2f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.surfaceElevated)
                            .border(1.5.dp, colors.borderSubtle, RoundedCornerShape(12.dp))
                            .clickable { onVolumeDown() }
                            .testTag("ytmusic_vol_down_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.VolumeDown,
                            contentDescription = stringResource(R.string.cd_volume_down),
                            tint = colors.tungstenText,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .weight(1.2f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.amberPrimary.copy(alpha = 0.22f))
                            .border(1.5.dp, colors.amberPrimary, RoundedCornerShape(12.dp))
                            .clickable { onVolumeUp() }
                            .testTag("ytmusic_vol_up_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = stringResource(R.string.cd_volume_up),
                            tint = colors.amberGlow,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun IviTransportKey(
    icon: ImageVector,
    contentDescription: String,
    isPrimary: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCockpitColors.current
    Box(
        modifier = modifier
            .height(56.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (isPrimary) colors.amberPrimary else colors.surfaceElevated)
            .border(
                1.5.dp,
                if (isPrimary) colors.amberGlow else colors.borderSubtle,
                RoundedCornerShape(14.dp)
            )
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (isPrimary) Color(0xFF0A0705) else colors.tungstenText,
            modifier = Modifier.size(30.dp)
        )
    }
}

/**
 * Compact BMW X3 F25 Half-Screen Header Strip shown when the tablet is split 50/50
 * alongside Google Maps, Waze, or Yanosik — combines Giant Clock + Live GPS Speedometer.
 */
@Composable
fun SplitScreenHeaderCard(
    timeText: String,
    dateText: String,
    displaySpeed: Int,
    unitLabel: String,
    hasGpsFix: Boolean,
    driveMode: DriveMode,
    onCycleDriveMode: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCockpitColors.current
    val modeLabel = when (driveMode) {
        DriveMode.COMFORT -> stringResource(R.string.mode_comfort)
        DriveMode.SPORT -> stringResource(R.string.mode_sport)
        DriveMode.NIGHT -> stringResource(R.string.mode_night)
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .testTag("split_screen_header_card"),
        shape = RoundedCornerShape(18.dp),
        color = colors.surfacePanel,
        border = BorderStroke(1.5.dp, colors.bezelSilverMid.copy(alpha = 0.7f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            colors.amberPrimary.copy(alpha = 0.16f),
                            Color.Transparent
                        )
                    )
                )
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Left: Live Speedometer readout in F25 satin-silver framed badge
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = displaySpeed.toString(),
                    fontFamily = ChakraPetchFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 46.sp,
                    lineHeight = 46.sp,
                    color = colors.tungstenText,
                    modifier = Modifier.testTag("split_speed_text")
                )
                Column(modifier = Modifier.padding(bottom = 4.dp)) {
                    Text(
                        text = unitLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.amberPrimary
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(if (hasGpsFix) colors.gpsOk else colors.amberMuted)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.badge_split_50_50),
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.secondaryText
                        )
                    }
                }
            }

            // Right: Giant Digital Clock + Mode chip
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = timeText,
                    fontFamily = ChakraPetchFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 36.sp,
                    lineHeight = 36.sp,
                    color = colors.tungstenText
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (dateText.isNotBlank()) {
                        Text(
                            text = dateText,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.amberGlow
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(colors.amberPrimary.copy(alpha = 0.22f))
                            .border(1.dp, colors.amberPrimary, RoundedCornerShape(8.dp))
                            .clickable { onCycleDriveMode() }
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = modeLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.tungstenText
                        )
                    }
                }
            }
        }
    }
}

