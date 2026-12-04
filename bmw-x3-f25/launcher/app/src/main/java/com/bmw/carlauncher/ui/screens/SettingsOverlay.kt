package com.bmw.carlauncher.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.bmw.carlauncher.model.CockpitSettings
import com.bmw.carlauncher.model.DriveMode
import com.bmw.carlauncher.model.KnownAutoApps
import com.bmw.carlauncher.model.SpeedUnit
import com.bmw.carlauncher.theme.ChakraPetchFamily
import com.bmw.carlauncher.theme.LocalCockpitColors
import com.example.R

@Composable
fun SettingsOverlay(
    settings: CockpitSettings,
    hasLocationPermission: Boolean,
    onSelectDriveMode: (DriveMode) -> Unit,
    onSelectSpeedUnit: (SpeedUnit) -> Unit,
    onSelectMaxScale: (Int) -> Unit,
    onSetKeepScreenOn: (Boolean) -> Unit,
    onSetNavSplitScreen: (Boolean) -> Unit,
    onSelectAutoSplitNav: (String?) -> Unit,
    onSetAndroidAutoFullscreen: (Boolean) -> Unit,
    onSetNightDimmerIntensity: (Float) -> Unit,
    onRequestLocationPermission: () -> Unit,
    onOpenHomeLauncherSettings: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onClose() }
    val colors = LocalCockpitColors.current

    Surface(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .testTag("settings_overlay"),
        shape = RoundedCornerShape(20.dp),
        color = colors.surfacePanel,
        border = BorderStroke(1.5.dp, colors.borderSubtle)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.settings_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.amberPrimary
                )
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(colors.surfaceElevated)
                        .border(1.5.dp, colors.borderSubtle, CircleShape)
                        .clickable { onClose() }
                        .testTag("settings_close_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.cd_close_overlay),
                        tint = colors.amberGlow,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Row 1: Drive Mode & Speed Unit
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SettingsSectionCard(
                        title = stringResource(R.string.settings_drive_mode),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            DriveMode.entries.forEach { mode ->
                                val label = when (mode) {
                                    DriveMode.COMFORT -> stringResource(R.string.mode_comfort)
                                    DriveMode.SPORT -> stringResource(R.string.mode_sport)
                                    DriveMode.NIGHT -> stringResource(R.string.mode_night)
                                }
                                SettingsChoiceChip(
                                    label = label,
                                    selected = settings.driveMode == mode,
                                    onClick = { onSelectDriveMode(mode) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    SettingsSectionCard(
                        title = stringResource(R.string.settings_speed_unit),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SettingsChoiceChip(
                                label = stringResource(R.string.unit_kmh),
                                selected = settings.speedUnit == SpeedUnit.KMH,
                                onClick = { onSelectSpeedUnit(SpeedUnit.KMH) },
                                modifier = Modifier.weight(1f)
                            )
                            SettingsChoiceChip(
                                label = stringResource(R.string.unit_mph),
                                selected = settings.speedUnit == SpeedUnit.MPH,
                                onClick = { onSelectSpeedUnit(SpeedUnit.MPH) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // Row 2: Speedometer Scale & Keep Screen On
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SettingsSectionCard(
                        title = stringResource(R.string.settings_gauge_scale),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(220, 260, 280).forEach { scale ->
                                SettingsChoiceChip(
                                    label = "$scale",
                                    selected = settings.maxScaleKmh == scale,
                                    onClick = { onSelectMaxScale(scale) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    SettingsSectionCard(
                        title = stringResource(R.string.settings_keep_screen_on),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (settings.keepScreenOn) "AKTYWNY" else "WYŁĄCZONY",
                                style = MaterialTheme.typography.titleMedium,
                                fontFamily = ChakraPetchFamily,
                                color = if (settings.keepScreenOn) colors.amberGlow else colors.secondaryText
                            )
                            Switch(
                                checked = settings.keepScreenOn,
                                onCheckedChange = onSetKeepScreenOn,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color(0xFF0A0705),
                                    checkedTrackColor = colors.amberPrimary,
                                    uncheckedThumbColor = colors.secondaryText,
                                    uncheckedTrackColor = colors.surfaceElevated
                                ),
                                modifier = Modifier.testTag("settings_keep_screen_switch")
                            )
                        }
                    }
                }

                // Row 3: Split-Screen 50/50 for Navigation & Night Dimmer Slider
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SettingsSectionCard(
                        title = stringResource(R.string.settings_nav_split_screen),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (settings.navSplitScreenEnabled) "SPLIT 50/50" else "PEŁNY EKRAN",
                                style = MaterialTheme.typography.titleMedium,
                                fontFamily = ChakraPetchFamily,
                                color = if (settings.navSplitScreenEnabled) colors.amberGlow else colors.secondaryText
                            )
                            Switch(
                                checked = settings.navSplitScreenEnabled,
                                onCheckedChange = onSetNavSplitScreen,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color(0xFF0A0B0D),
                                    checkedTrackColor = colors.amberPrimary,
                                    uncheckedThumbColor = colors.secondaryText,
                                    uncheckedTrackColor = colors.surfaceElevated
                                ),
                                modifier = Modifier.testTag("settings_nav_split_switch")
                            )
                        }
                    }

                    SettingsSectionCard(
                        title = "${stringResource(R.string.settings_night_dimmer)} (${(settings.nightDimmerIntensity * 100).toInt()}%)",
                        modifier = Modifier.weight(1f)
                    ) {
                        Slider(
                            value = settings.nightDimmerIntensity,
                            onValueChange = onSetNightDimmerIntensity,
                            valueRange = 0.1f..0.75f,
                            colors = SliderDefaults.colors(
                                thumbColor = colors.amberGlow,
                                activeTrackColor = colors.amberPrimary,
                                inactiveTrackColor = colors.gaugeTrack
                            ),
                            modifier = Modifier.testTag("settings_dimmer_slider")
                        )
                    }
                }

                // Row 3b: Automatic 50/50 Horizontal Split on Startup & Android Auto Launch Mode
                SettingsSectionCard(
                    title = stringResource(R.string.settings_auto_split_start)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val options = listOf(
                            null to stringResource(R.string.settings_auto_split_off),
                            KnownAutoApps.WAZE to stringResource(R.string.app_waze),
                            KnownAutoApps.YANOSIK to stringResource(R.string.app_yanosik),
                            KnownAutoApps.GOOGLE_MAPS to stringResource(R.string.app_google_maps),
                            KnownAutoApps.ANDROID_AUTO_AUTO_DETECT to stringResource(R.string.tile_android_auto)
                        )
                        options.forEach { (pkg, label) ->
                            SettingsChoiceChip(
                                label = label,
                                selected = settings.autoSplitNavPackage == pkg,
                                onClick = { onSelectAutoSplitNav(pkg) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                SettingsSectionCard(
                    title = stringResource(R.string.settings_aa_launch_mode)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SettingsChoiceChip(
                            label = stringResource(R.string.aa_mode_split),
                            selected = !settings.androidAutoFullscreen,
                            onClick = { onSetAndroidAutoFullscreen(false) },
                            modifier = Modifier.weight(1f)
                        )
                        SettingsChoiceChip(
                            label = stringResource(R.string.aa_mode_fullscreen),
                            selected = settings.androidAutoFullscreen,
                            onClick = { onSetAndroidAutoFullscreen(true) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Row 4: GPS Permission & Default Android Home Launcher Setup
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(enabled = !hasLocationPermission) { onRequestLocationPermission() }
                            .testTag("settings_gps_permission_card"),
                        shape = RoundedCornerShape(14.dp),
                        color = colors.surfaceElevated,
                        border = BorderStroke(
                            1.5.dp,
                            if (hasLocationPermission) colors.gpsOk.copy(alpha = 0.7f) else colors.amberPrimary
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.GpsFixed,
                                contentDescription = null,
                                tint = if (hasLocationPermission) colors.gpsOk else colors.amberGlow,
                                modifier = Modifier.size(26.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = stringResource(R.string.settings_gps_permission),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.tungstenText
                                )
                                Text(
                                    text = stringResource(
                                        if (hasLocationPermission) R.string.settings_gps_granted
                                        else R.string.settings_gps_request
                                    ),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (hasLocationPermission) colors.gpsOk else colors.amberPrimary
                                )
                            }
                        }
                    }

                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onOpenHomeLauncherSettings() }
                            .testTag("settings_default_home_card"),
                        shape = RoundedCornerShape(14.dp),
                        color = colors.amberPrimary.copy(alpha = 0.22f),
                        border = BorderStroke(1.5.dp, colors.amberPrimary)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Home,
                                contentDescription = null,
                                tint = colors.amberGlow,
                                modifier = Modifier.size(26.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = stringResource(R.string.settings_set_home),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.tungstenText
                                )
                                Text(
                                    text = stringResource(R.string.settings_set_home_desc),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.secondaryText,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val colors = LocalCockpitColors.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(colors.surfaceElevated)
            .border(1.dp, colors.borderSubtle, RoundedCornerShape(14.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = colors.amberPrimary
        )
        content()
    }
}

@Composable
private fun SettingsChoiceChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCockpitColors.current
    Box(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) colors.amberPrimary else colors.background.copy(alpha = 0.7f))
            .border(
                1.5.dp,
                if (selected) colors.amberGlow else colors.borderSubtle,
                RoundedCornerShape(12.dp)
            )
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) Color(0xFF0A0705) else colors.tungstenText,
            maxLines = 1
        )
    }
}
