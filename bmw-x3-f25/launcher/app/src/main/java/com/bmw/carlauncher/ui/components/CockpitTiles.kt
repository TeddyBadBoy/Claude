package com.bmw.carlauncher.ui.components

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Speed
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
import com.bmw.carlauncher.model.CockpitSection
import com.bmw.carlauncher.model.DeviceTelemetry
import com.bmw.carlauncher.model.DriveMode
import com.bmw.carlauncher.model.GpsTelemetry
import com.bmw.carlauncher.model.InstalledApp
import com.bmw.carlauncher.theme.ChakraPetchFamily
import com.bmw.carlauncher.theme.LocalCockpitColors
import com.example.R
import java.util.Locale

@Composable
fun CockpitStatusBar(
    timeText: String,
    dateText: String,
    driveMode: DriveMode,
    device: DeviceTelemetry,
    nightDimmerEnabled: Boolean,
    onCycleDriveMode: () -> Unit,
    onToggleNightDimmer: () -> Unit,
    onOpenSettings: () -> Unit,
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
            .statusBarsPadding()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        shape = RoundedCornerShape(14.dp),
        color = colors.surfacePanel,
        border = BorderStroke(1.dp, colors.borderSubtle)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Left: BMW Amber Drive Mode selector pill
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    colors.amberPrimary.copy(alpha = 0.28f),
                                    colors.amberMuted.copy(alpha = 0.18f)
                                )
                            )
                        )
                        .border(1.dp, colors.amberPrimary.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
                        .clickable { onCycleDriveMode() }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .testTag("drive_mode_button")
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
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

                // Battery / Ignition Charging indicator
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(colors.surfaceElevated)
                        .border(1.dp, colors.borderSubtle, RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = if (device.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                        contentDescription = null,
                        tint = if (device.isCharging) colors.chargingAmber else colors.secondaryText,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "${device.batteryPercent}%",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.tungstenText
                    )
                }
            }

            // Center: Crisp BMW Cockpit Digital Clock & Date
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = timeText,
                    fontFamily = ChakraPetchFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    color = colors.tungstenText,
                    modifier = Modifier.testTag("cockpit_clock_text")
                )
                if (dateText.isNotBlank()) {
                    Text(
                        text = dateText,
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.amberPrimary,
                        maxLines = 1
                    )
                }
            }

            // Right: Night Dimmer & Settings
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (nightDimmerEnabled) colors.amberPrimary.copy(alpha = 0.28f)
                            else colors.surfaceElevated
                        )
                        .border(
                            1.dp,
                            if (nightDimmerEnabled) colors.amberPrimary else colors.borderSubtle,
                            RoundedCornerShape(10.dp)
                        )
                        .clickable { onToggleNightDimmer() }
                        .testTag("night_dimmer_toggle"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (nightDimmerEnabled) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                        contentDescription = stringResource(R.string.cd_night_dimmer),
                        tint = if (nightDimmerEnabled) colors.amberGlow else colors.secondaryText,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(colors.surfaceElevated)
                        .border(1.dp, colors.borderSubtle, RoundedCornerShape(10.dp))
                        .clickable { onOpenSettings() }
                        .testTag("status_settings_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = stringResource(R.string.tile_settings),
                        tint = colors.amberPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun NavigationTile(
    navApp: InstalledApp?,
    gps: GpsTelemetry,
    onLaunchNav: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCockpitColors.current

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable { onLaunchNav() }
            .testTag("navigation_hero_tile"),
        shape = RoundedCornerShape(18.dp),
        color = colors.surfacePanel,
        border = BorderStroke(1.dp, colors.borderSubtle)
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(colors.amberPrimary.copy(alpha = 0.22f))
                            .border(1.dp, colors.amberPrimary.copy(alpha = 0.7f), RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Navigation,
                            contentDescription = null,
                            tint = colors.amberGlow,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.tile_navigation),
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.amberPrimary
                        )
                        Text(
                            text = navApp?.label ?: stringResource(R.string.tile_navigation_none),
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.tungstenText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Live GPS coordinates / heading block
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.surfaceElevated)
                    .border(1.dp, colors.borderSubtle, RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                val coordsText = if (gps.latitude != null && gps.longitude != null) {
                    String.format(Locale.US, "%.4f°N  %.4f°E", gps.latitude, gps.longitude)
                } else {
                    stringResource(R.string.tile_navigation_coords_waiting)
                }
                Text(
                    text = coordsText,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (gps.hasFix) colors.tungstenText else colors.secondaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                val accuracyText = gps.accuracyMeters?.let { "±${it.toInt()}m" } ?: "--"
                Text(
                    text = "${stringResource(R.string.accuracy_label)} $accuracyText  •  ${gps.compassCardinal()}",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.amberPrimary
                )
            }

            // Launch CTA bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.amberPrimary)
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Navigation,
                    contentDescription = null,
                    tint = Color(0xFF0A0705),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.tile_navigation_launch),
                    style = MaterialTheme.typography.labelLarge,
                    color = Color(0xFF0A0705),
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun MediaControlTile(
    musicApp: InstalledApp?,
    device: DeviceTelemetry,
    onPrevious: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onVolumeDown: () -> Unit,
    onVolumeUp: () -> Unit,
    onVolumeMute: () -> Unit,
    onLaunchPlayer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCockpitColors.current

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .testTag("media_control_tile"),
        shape = RoundedCornerShape(18.dp),
        color = colors.surfacePanel,
        border = BorderStroke(1.dp, colors.borderSubtle)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header row + open player button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(colors.amberMuted.copy(alpha = 0.35f))
                            .border(1.dp, colors.amberPrimary.copy(alpha = 0.6f), RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MusicNote,
                            contentDescription = null,
                            tint = colors.amberGlow,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.tile_media),
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.amberPrimary,
                            maxLines = 1
                        )
                        Text(
                            text = musicApp?.label ?: stringResource(R.string.tile_media_system_control),
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.tungstenText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(colors.surfaceElevated)
                        .border(1.dp, colors.amberPrimary.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                        .clickable { onLaunchPlayer() }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .testTag("launch_music_app_button")
                ) {
                    Text(
                        text = stringResource(R.string.tile_media_open_player),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.amberGlow
                    )
                }
            }

            // Large glove-friendly Transport Controls (Prev / Play-Pause / Next)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MediaTransportButton(
                    icon = Icons.Rounded.SkipPrevious,
                    contentDescription = stringResource(R.string.cd_media_prev),
                    isPrimary = false,
                    onClick = onPrevious,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("media_prev_button")
                )
                MediaTransportButton(
                    icon = Icons.Rounded.PlayArrow,
                    contentDescription = stringResource(R.string.cd_media_play_pause),
                    isPrimary = true,
                    onClick = onPlayPause,
                    modifier = Modifier
                        .weight(1.25f)
                        .testTag("media_play_pause_button")
                )
                MediaTransportButton(
                    icon = Icons.Rounded.SkipNext,
                    contentDescription = stringResource(R.string.cd_media_next),
                    isPrimary = false,
                    onClick = onNext,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("media_next_button")
                )
            }

            // Live AudioManager Volume Bar & Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(colors.surfaceElevated)
                        .border(1.dp, colors.borderSubtle, RoundedCornerShape(8.dp))
                        .clickable { onVolumeMute() }
                        .testTag("media_mute_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (device.isMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeDown,
                        contentDescription = stringResource(R.string.cd_volume_mute),
                        tint = if (device.isMuted) colors.redline else colors.amberPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "VOL",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.secondaryText
                        )
                        Text(
                            text = "${device.volumePercent}%",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = ChakraPetchFamily,
                            color = colors.tungstenText
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { device.volumePercent / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = if (device.isMuted) colors.amberMuted else colors.amberPrimary,
                        trackColor = colors.gaugeTrack
                    )
                }

                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(colors.surfaceElevated)
                        .border(1.dp, colors.borderSubtle, RoundedCornerShape(8.dp))
                        .clickable { onVolumeDown() }
                        .testTag("media_vol_down_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Text("−", color = colors.tungstenText, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                }
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(colors.surfaceElevated)
                        .border(1.dp, colors.borderSubtle, RoundedCornerShape(8.dp))
                        .clickable { onVolumeUp() }
                        .testTag("media_vol_up_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Text("+", color = colors.amberGlow, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                }
            }
        }
    }
}

@Composable
private fun MediaTransportButton(
    icon: ImageVector,
    contentDescription: String,
    isPrimary: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCockpitColors.current
    Box(
        modifier = modifier
            .height(50.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (isPrimary) colors.amberPrimary else colors.surfaceElevated
            )
            .border(
                1.dp,
                if (isPrimary) colors.amberGlow else colors.borderSubtle,
                RoundedCornerShape(12.dp)
            )
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (isPrimary) Color(0xFF0A0705) else colors.tungstenText,
            modifier = Modifier.size(28.dp)
        )
    }
}

@Composable
fun ShortcutsAndTelemetryPanel(
    pinnedApps: List<InstalledApp>,
    device: DeviceTelemetry,
    onLaunchApp: (String) -> Unit,
    onOpenDrawer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCockpitColors.current

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .testTag("shortcuts_telemetry_panel"),
        shape = RoundedCornerShape(18.dp),
        color = colors.surfacePanel,
        border = BorderStroke(1.dp, colors.borderSubtle)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header + Live Tablet Power / Ignition Telemetry chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.tile_shortcuts),
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.amberPrimary
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val voltageV = if (device.batteryVoltageMv > 0) {
                        String.format(Locale.US, "%.2fV", device.batteryVoltageMv / 1000f)
                    } else "--"
                    val tempStr = if (device.batteryTempC > 0f) {
                        String.format(Locale.US, "%.1f°C", device.batteryTempC)
                    } else "--"

                    TelemetryMiniPill(
                        text = if (device.isCharging) "USB ${stringResource(R.string.charging_label)}" else "${stringResource(R.string.battery_label)} ${device.batteryPercent}%",
                        accent = if (device.isCharging) colors.chargingAmber else colors.secondaryText
                    )
                    TelemetryMiniPill(text = voltageV, accent = colors.tungstenText)
                    TelemetryMiniPill(text = tempStr, accent = colors.amberGlow)
                }
            }

            // Pinned Real Android Apps Row
            if (pinnedApps.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clickable { onOpenDrawer() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.tile_shortcuts_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.secondaryText
                    )
                }
            } else {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    pinnedApps.take(6).forEach { app ->
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(12.dp))
                                .background(colors.surfaceElevated)
                                .border(1.dp, colors.borderSubtle, RoundedCornerShape(12.dp))
                                .clickable { onLaunchApp(app.packageName) }
                                .padding(horizontal = 6.dp, vertical = 6.dp)
                                .testTag("pinned_app_${app.packageName}"),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            if (app.icon != null) {
                                Image(
                                    bitmap = app.icon,
                                    contentDescription = app.label,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Apps,
                                    contentDescription = app.label,
                                    tint = colors.amberPrimary,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = app.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.tungstenText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TelemetryMiniPill(text: String, accent: Color) {
    val colors = LocalCockpitColors.current
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(colors.surfaceElevated)
            .border(1.dp, colors.borderSubtle, RoundedCornerShape(6.dp))
            .padding(horizontal = 7.dp, vertical = 3.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontFamily = ChakraPetchFamily,
            color = accent,
            maxLines = 1
        )
    }
}

@Composable
fun AutomotiveBottomDock(
    activeSection: CockpitSection,
    onSelectCockpit: () -> Unit,
    onLaunchNavigation: () -> Unit,
    onLaunchMusic: () -> Unit,
    onLaunchPhone: () -> Unit,
    onSelectApps: () -> Unit,
    onSelectSettings: () -> Unit,
    onVolumeDown: () -> Unit,
    onVolumeUp: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCockpitColors.current

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        shape = RoundedCornerShape(16.dp),
        color = colors.surfacePanel,
        border = BorderStroke(1.dp, colors.borderSubtle)
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val showLabels = maxWidth >= 600.dp

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                DockActionItem(
                    icon = Icons.Rounded.Speed,
                    label = stringResource(R.string.tile_cockpit),
                    showLabel = showLabels,
                    selected = activeSection == CockpitSection.DASHBOARD,
                    onClick = onSelectCockpit,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("dock_cockpit_button")
                )
                DockActionItem(
                    icon = Icons.Rounded.Navigation,
                    label = stringResource(R.string.tile_navigation),
                    showLabel = showLabels,
                    selected = false,
                    onClick = onLaunchNavigation,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("dock_nav_button")
                )
                DockActionItem(
                    icon = Icons.Rounded.MusicNote,
                    label = stringResource(R.string.drawer_filter_media),
                    showLabel = showLabels,
                    selected = false,
                    onClick = onLaunchMusic,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("dock_music_button")
                )
                if (showLabels) {
                    DockActionItem(
                        icon = Icons.Rounded.Phone,
                        label = stringResource(R.string.tile_phone),
                        showLabel = true,
                        selected = false,
                        onClick = onLaunchPhone,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("dock_phone_button")
                    )
                }
                DockActionItem(
                    icon = Icons.Rounded.Apps,
                    label = stringResource(R.string.tile_apps),
                    showLabel = showLabels,
                    selected = activeSection == CockpitSection.APP_DRAWER,
                    onClick = onSelectApps,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("dock_apps_button")
                )
                DockActionItem(
                    icon = Icons.Rounded.Settings,
                    label = stringResource(R.string.tile_settings),
                    showLabel = showLabels,
                    selected = activeSection == CockpitSection.SETTINGS,
                    onClick = onSelectSettings,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("dock_settings_button")
                )

                // Quick eyes-free Volume -/+ buttons on right edge
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.surfaceElevated)
                            .border(1.dp, colors.borderSubtle, RoundedCornerShape(12.dp))
                            .clickable { onVolumeDown() }
                            .testTag("dock_vol_down_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.VolumeDown,
                            contentDescription = stringResource(R.string.cd_volume_down),
                            tint = colors.tungstenText,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.surfaceElevated)
                            .border(1.dp, colors.borderSubtle, RoundedCornerShape(12.dp))
                            .clickable { onVolumeUp() }
                            .testTag("dock_vol_up_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = stringResource(R.string.cd_volume_up),
                            tint = colors.amberGlow,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DockActionItem(
    icon: ImageVector,
    label: String,
    showLabel: Boolean,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCockpitColors.current
    Row(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (selected) colors.amberPrimary.copy(alpha = 0.22f) else colors.surfaceElevated
            )
            .border(
                1.dp,
                if (selected) colors.amberPrimary else colors.borderSubtle,
                RoundedCornerShape(12.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = if (showLabel) 8.dp else 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) colors.amberGlow else colors.secondaryText,
            modifier = Modifier.size(22.dp)
        )
        if (showLabel) {
            Spacer(Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) colors.tungstenText else colors.secondaryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
