package com.bmw.carlauncher

import android.Manifest
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.graphics.Color as AndroidColor
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bmw.carlauncher.model.CockpitSection
import com.bmw.carlauncher.model.CockpitUiState
import com.bmw.carlauncher.model.DriveMode
import com.bmw.carlauncher.model.KnownAutoApps
import com.bmw.carlauncher.model.SpeedUnit
import com.bmw.carlauncher.theme.BmwAmberTheme
import com.bmw.carlauncher.theme.LocalCockpitColors
import com.bmw.carlauncher.ui.components.AmberSpeedometerCard
import com.bmw.carlauncher.ui.components.AndroidAutoGridTile
import com.bmw.carlauncher.ui.components.AutomotiveBottomDock
import com.bmw.carlauncher.ui.components.GiantIviClockCard
import com.bmw.carlauncher.ui.components.NavigationShortcutsPanel
import com.bmw.carlauncher.ui.components.SplitScreenHeaderCard
import com.bmw.carlauncher.ui.components.SpotifyGridTile
import com.bmw.carlauncher.ui.components.TripComputerGridTile
import com.bmw.carlauncher.ui.components.TwinDialCockpitLayout
import com.bmw.carlauncher.ui.components.VehicleStatusGridTile
import com.bmw.carlauncher.ui.components.WeatherGridTile
import com.bmw.carlauncher.ui.components.YouTubeMusicGridTile
import com.bmw.carlauncher.ui.screens.AppDrawerOverlay
import com.bmw.carlauncher.ui.screens.SettingsOverlay
import com.bmw.carlauncher.viewmodel.CockpitViewModel
import com.example.R

class MainActivity : ComponentActivity() {

    private val viewModel: CockpitViewModel by viewModels()
    private var isInSplitScreenMode by mutableStateOf(false)
    private var autoSplitTriggered = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enforceLandscapeOrientation()
        isInSplitScreenMode = isInMultiWindowMode

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            // Automatic 50/50 horizontal split on startup when configured
            LaunchedEffect(uiState.settings.autoSplitNavPackage, uiState.appsLoaded) {
                val autoPkg = uiState.settings.autoSplitNavPackage
                if (!autoSplitTriggered && uiState.appsLoaded && autoPkg != null && !isInSplitScreenMode) {
                    autoSplitTriggered = true
                    if (autoPkg == KnownAutoApps.ANDROID_AUTO_AUTO_DETECT) {
                        viewModel.launchAndroidAutoReceiver(this@MainActivity, forceFullscreen = false)
                    } else {
                        val label = uiState.findApp(autoPkg)?.label ?: autoPkg
                        viewModel.launchNavigationInSplitScreen(this@MainActivity, autoPkg, label)
                    }
                }
            }

            // Sync Keep Screen On flag for continuous in-car visibility on Galaxy Tab A11
            LaunchedEffect(uiState.settings.keepScreenOn) {
                if (uiState.settings.keepScreenOn) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                }
            }

            // Lifecycle-aware GPS & hardware battery/volume telemetry binding
            val lifecycleOwner = LocalLifecycleOwner.current
            DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    when (event) {
                        Lifecycle.Event.ON_START -> viewModel.onStartTelemetry()
                        Lifecycle.Event.ON_STOP -> viewModel.onStopTelemetry()
                        else -> Unit
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose {
                    lifecycleOwner.lifecycle.removeObserver(observer)
                    viewModel.onStopTelemetry()
                }
            }

            // Runtime foreground location permission flow for live GPS speedometer & route weather
            val locationPermissionLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestMultiplePermissions()
            ) {
                viewModel.onLocationPermissionResult()
            }

            val requestLocation: () -> Unit = {
                locationPermissionLauncher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            }

            // Consume Back press on root launcher screen to behave cleanly as an Android Home Launcher
            BackHandler(enabled = uiState.activeSection == CockpitSection.DASHBOARD) {
                // Intentionally remain on cockpit home screen
            }

            BmwAmberTheme(driveMode = uiState.settings.driveMode) {
                AmberCockpitRoot(
                    state = uiState,
                    isInSplitScreen = isInSplitScreenMode,
                    onCycleDriveMode = viewModel::cycleDriveMode,
                    onToggleNightDimmer = viewModel::toggleNightDimmer,
                    onResetTrip = viewModel::resetTripComputer,
                    onAdjustTargetDistance = viewModel::adjustTargetTripDistance,
                    onRequestLocationPermission = requestLocation,
                    onRefreshWeather = viewModel::refreshWeather,
                    onLaunchNavSplitScreen = { pkg, name ->
                        viewModel.launchNavigationInSplitScreen(this@MainActivity, pkg, name)
                    },
                    onLaunchKnownApp = { pkg, name ->
                        viewModel.launchKnownApp(this@MainActivity, pkg, name)
                    },
                    onLaunchAndroidAuto = {
                        viewModel.launchAndroidAutoReceiver(this@MainActivity)
                    },
                    onLaunchApp = { pkg ->
                        viewModel.launchApp(this@MainActivity, pkg)
                    },
                    onLaunchPreferredNav = {
                        viewModel.launchPreferredNavigation(this@MainActivity)
                    },
                    onLaunchPreferredMusic = {
                        viewModel.launchPreferredMusic(this@MainActivity)
                    },
                    onLaunchDialer = {
                        viewModel.launchDialer(this@MainActivity)
                    },
                    onTogglePinnedApp = viewModel::togglePinnedApp,
                    onMediaPrevious = viewModel::mediaPrevious,
                    onMediaPlayPause = viewModel::mediaPlayPause,
                    onMediaNext = viewModel::mediaNext,
                    onVolumeDown = viewModel::volumeDown,
                    onVolumeUp = viewModel::volumeUp,
                    onVolumeMute = viewModel::volumeToggleMute,
                    onOpenSection = viewModel::openSection,
                    onSelectDriveMode = viewModel::setDriveMode,
                    onSelectSpeedUnit = viewModel::setSpeedUnit,
                    onSelectMaxScale = viewModel::setMaxScaleKmh,
                    onSetKeepScreenOn = viewModel::setKeepScreenOn,
                    onSetNavSplitScreen = viewModel::setNavSplitScreenEnabled,
                    onSelectAutoSplitNav = viewModel::setAutoSplitNavPackage,
                    onSetAndroidAutoFullscreen = viewModel::setAndroidAutoFullscreen,
                    onSetNightDimmerIntensity = viewModel::setNightDimmerIntensity,
                    onOpenHomeLauncherSettings = viewModel::openHomeLauncherSettings
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        enforceLandscapeOrientation()
    }

    override fun onMultiWindowModeChanged(isInMultiWindowMode: Boolean, newConfig: Configuration) {
        super.onMultiWindowModeChanged(isInMultiWindowMode, newConfig)
        isInSplitScreenMode = isInMultiWindowMode
    }

    private fun enforceLandscapeOrientation() {
        runCatching {
            if (requestedOrientation != ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE) {
                requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
            }
        }
    }
}

@Composable
private fun AmberCockpitRoot(
    state: CockpitUiState,
    isInSplitScreen: Boolean,
    onCycleDriveMode: () -> Unit,
    onToggleNightDimmer: () -> Unit,
    onResetTrip: () -> Unit,
    onAdjustTargetDistance: (Double) -> Unit,
    onRequestLocationPermission: () -> Unit,
    onRefreshWeather: () -> Unit,
    onLaunchNavSplitScreen: (String, String) -> Unit,
    onLaunchKnownApp: (String, String) -> Unit,
    onLaunchAndroidAuto: () -> Unit,
    onLaunchApp: (String) -> Unit,
    onLaunchPreferredNav: () -> Unit,
    onLaunchPreferredMusic: () -> Unit,
    onLaunchDialer: () -> Unit,
    onTogglePinnedApp: (String) -> Unit,
    onMediaPrevious: () -> Unit,
    onMediaPlayPause: () -> Unit,
    onMediaNext: () -> Unit,
    onVolumeDown: () -> Unit,
    onVolumeUp: () -> Unit,
    onVolumeMute: () -> Unit,
    onOpenSection: (CockpitSection) -> Unit,
    onSelectDriveMode: (DriveMode) -> Unit,
    onSelectSpeedUnit: (SpeedUnit) -> Unit,
    onSelectMaxScale: (Int) -> Unit,
    onSetKeepScreenOn: (Boolean) -> Unit,
    onSetNavSplitScreen: (Boolean) -> Unit,
    onSelectAutoSplitNav: (String?) -> Unit,
    onSetAndroidAutoFullscreen: (Boolean) -> Unit,
    onSetNightDimmerIntensity: (Float) -> Unit,
    onOpenHomeLauncherSettings: () -> Unit
) {
    val colors = LocalCockpitColors.current
    var showGridDashboard by remember { mutableStateOf(false) }

    // Pressing Back from the 2x2 Grid dashboard returns smoothly to the Twin-Dial Cockpit view
    BackHandler(enabled = state.activeSection == CockpitSection.DASHBOARD && showGridDashboard && !isInSplitScreen) {
        showGridDashboard = false
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .testTag("amber_cockpit_root")
    ) {
        // Subtle brushed-carbon dashboard texture tuned for BMW X3 F25 matte anthracite
        Image(
            painter = painterResource(id = R.drawable.img_cockpit_backdrop_1796088287330),
            contentDescription = stringResource(R.string.cd_cockpit_backdrop),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.14f)
        )

        val useTwinDialHero = state.activeSection == CockpitSection.DASHBOARD && !showGridDashboard && !isInSplitScreen

        if (useTwinDialHero) {
            TwinDialCockpitLayout(
                state = state,
                onCycleDriveMode = onCycleDriveMode,
                onToggleNightDimmer = onToggleNightDimmer,
                onResetTrip = onResetTrip,
                onRequestLocationPermission = onRequestLocationPermission,
                onRefreshWeather = onRefreshWeather,
                onLaunchNavSplitScreen = onLaunchNavSplitScreen,
                onLaunchKnownApp = onLaunchKnownApp,
                onLaunchAndroidAuto = onLaunchAndroidAuto,
                onMediaPrevious = onMediaPrevious,
                onMediaPlayPause = onMediaPlayPause,
                onMediaNext = onMediaNext,
                onVolumeDown = onVolumeDown,
                onVolumeUp = onVolumeUp,
                onOpenApps = { onOpenSection(CockpitSection.APP_DRAWER) },
                onOpenSettings = { onOpenSection(CockpitSection.SETTINGS) },
                onToggleGridView = { showGridDashboard = true }
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
            ) {
                // Main Section Switcher (Grid/Split Dashboard / App Drawer / Cockpit Settings)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    AnimatedContent(
                        targetState = state.activeSection,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "cockpit_section_transition"
                    ) { section ->
                        when (section) {
                            CockpitSection.DASHBOARD -> {
                                CockpitDashboardLayout(
                                    state = state,
                                    isInSplitScreen = isInSplitScreen,
                                    onCycleDriveMode = onCycleDriveMode,
                                    onToggleNightDimmer = onToggleNightDimmer,
                                    onResetTrip = onResetTrip,
                                    onAdjustTargetDistance = onAdjustTargetDistance,
                                    onRequestLocationPermission = onRequestLocationPermission,
                                    onRefreshWeather = onRefreshWeather,
                                    onLaunchNavSplitScreen = onLaunchNavSplitScreen,
                                    onLaunchKnownApp = onLaunchKnownApp,
                                    onLaunchAndroidAuto = onLaunchAndroidAuto,
                                    onSetAndroidAutoFullscreen = onSetAndroidAutoFullscreen,
                                    onMediaPrevious = onMediaPrevious,
                                    onMediaPlayPause = onMediaPlayPause,
                                    onMediaNext = onMediaNext,
                                    onVolumeDown = onVolumeDown,
                                    onVolumeUp = onVolumeUp,
                                    onVolumeMute = onVolumeMute
                                )
                            }

                            CockpitSection.APP_DRAWER -> {
                                AppDrawerOverlay(
                                    apps = state.installedApps,
                                    pinnedPackages = state.settings.pinnedPackages,
                                    onLaunchApp = onLaunchApp,
                                    onTogglePin = onTogglePinnedApp,
                                    onClose = { onOpenSection(CockpitSection.DASHBOARD) }
                                )
                            }

                            CockpitSection.SETTINGS -> {
                                SettingsOverlay(
                                    settings = state.settings,
                                    hasLocationPermission = state.gps.hasPermission,
                                    onSelectDriveMode = onSelectDriveMode,
                                    onSelectSpeedUnit = onSelectSpeedUnit,
                                    onSelectMaxScale = onSelectMaxScale,
                                    onSetKeepScreenOn = onSetKeepScreenOn,
                                    onSetNavSplitScreen = onSetNavSplitScreen,
                                    onSelectAutoSplitNav = onSelectAutoSplitNav,
                                    onSetAndroidAutoFullscreen = onSetAndroidAutoFullscreen,
                                    onSetNightDimmerIntensity = onSetNightDimmerIntensity,
                                    onRequestLocationPermission = onRequestLocationPermission,
                                    onOpenHomeLauncherSettings = onOpenHomeLauncherSettings,
                                    onClose = { onOpenSection(CockpitSection.DASHBOARD) }
                                )
                            }
                        }
                    }
                }

                // Persistent Automotive Bottom Dock with navigationBarsPadding()
                AutomotiveBottomDock(
                    activeSection = state.activeSection,
                    onSelectCockpit = {
                        showGridDashboard = false
                        onOpenSection(CockpitSection.DASHBOARD)
                    },
                    onLaunchNavigation = onLaunchPreferredNav,
                    onLaunchMusic = onLaunchPreferredMusic,
                    onLaunchPhone = onLaunchDialer,
                    onSelectApps = {
                        val next = if (state.activeSection == CockpitSection.APP_DRAWER) {
                            CockpitSection.DASHBOARD
                        } else {
                            CockpitSection.APP_DRAWER
                        }
                        onOpenSection(next)
                    },
                    onSelectSettings = {
                        val next = if (state.activeSection == CockpitSection.SETTINGS) {
                            CockpitSection.DASHBOARD
                        } else {
                            CockpitSection.SETTINGS
                        }
                        onOpenSection(next)
                    },
                    onVolumeDown = onVolumeDown,
                    onVolumeUp = onVolumeUp
                )
            }
        }

        // Transient BMW X3 F25 Status Toast Banner (non-blocking driving feedback)
        AnimatedVisibility(
            visible = state.statusToastMessage != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 12.dp)
        ) {
            state.statusToastMessage?.let { msg ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.surfaceElevated)
                        .border(1.5.dp, colors.amberPrimary, RoundedCornerShape(14.dp))
                        .padding(horizontal = 20.dp, vertical = 10.dp)
                        .testTag("cockpit_status_toast")
                ) {
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.tungstenText
                    )
                }
            }
        }

        // Non-interactive Night Dimmer optical veil for glare-free night driving
        if (state.settings.nightDimmerEnabled) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = state.settings.nightDimmerIntensity))
            )
        }
    }
}

/**
 * Adaptive IVI Dashboard tuned for Samsung Galaxy Tab A11 (8.7", 1340x800 landscape):
 * - Fullscreen landscape: Left F25 Speedometer + Giant Clock, Right Nav Shortcuts + 2x2 Grid.
 * - 50/50 Split-Screen alongside Google Maps / Waze / Yanosik: Dedicated zero-scroll half-width
 *   cockpit with combined Speed/Clock header, hot-swap Nav bar, and compact IVI Grid.
 */
@Composable
private fun CockpitDashboardLayout(
    state: CockpitUiState,
    isInSplitScreen: Boolean,
    onCycleDriveMode: () -> Unit,
    onToggleNightDimmer: () -> Unit,
    onResetTrip: () -> Unit,
    onAdjustTargetDistance: (Double) -> Unit,
    onRequestLocationPermission: () -> Unit,
    onRefreshWeather: () -> Unit,
    onLaunchNavSplitScreen: (String, String) -> Unit,
    onLaunchKnownApp: (String, String) -> Unit,
    onLaunchAndroidAuto: () -> Unit,
    onSetAndroidAutoFullscreen: (Boolean) -> Unit,
    onMediaPrevious: () -> Unit,
    onMediaPlayPause: () -> Unit,
    onMediaNext: () -> Unit,
    onVolumeDown: () -> Unit,
    onVolumeUp: () -> Unit,
    onVolumeMute: () -> Unit
) {
    val wazeName = stringResource(R.string.app_waze)
    val yanosikName = stringResource(R.string.app_yanosik)
    val mapsName = stringResource(R.string.app_google_maps)
    val unitLabel = stringResource(
        if (state.settings.speedUnit == SpeedUnit.KMH) R.string.unit_kmh else R.string.unit_mph
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        val availableHeight = maxHeight
        val availableWidth = maxWidth

        if (!isInSplitScreen) {
            // Fullscreen Horizontal Landscape Tablet Layout (Galaxy Tab A11 1340x800 — Always Landscape)
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Left Driver Cluster: Giant IVI Clock + BMW X3 F25 Circular Speedometer
                Column(
                    modifier = Modifier
                        .weight(0.38f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GiantIviClockCard(
                        timeText = state.timeText,
                        dateText = state.dateText,
                        driveMode = state.settings.driveMode,
                        nightDimmerEnabled = state.settings.nightDimmerEnabled,
                        onCycleDriveMode = onCycleDriveMode,
                        onToggleNightDimmer = onToggleNightDimmer
                    )
                    AmberSpeedometerCard(
                        gps = state.gps,
                        speedUnit = state.settings.speedUnit,
                        maxScaleKmh = state.settings.maxScaleKmh,
                        driveMode = state.settings.driveMode,
                        tripDurationSeconds = state.tripDurationSeconds,
                        onResetTrip = onResetTrip,
                        onRequestLocationPermission = onRequestLocationPermission,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    )
                }

                // Right IVI Console: Split-Screen Waze/Yanosik/Google Maps Panel + 2x2 Jetpack Compose Grid
                Column(
                    modifier = Modifier
                        .weight(0.62f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    NavigationShortcutsPanel(
                        wazeApp = state.findApp(KnownAutoApps.WAZE),
                        yanosikApp = state.findApp(KnownAutoApps.YANOSIK),
                        googleMapsApp = state.findApp(KnownAutoApps.GOOGLE_MAPS),
                        splitScreenEnabled = state.settings.navSplitScreenEnabled,
                        onLaunchWaze = { onLaunchNavSplitScreen(KnownAutoApps.WAZE, wazeName) },
                        onLaunchYanosik = { onLaunchNavSplitScreen(KnownAutoApps.YANOSIK, yanosikName) },
                        onLaunchGoogleMaps = { onLaunchNavSplitScreen(KnownAutoApps.GOOGLE_MAPS, mapsName) }
                    )

                    // Jetpack Compose Grid for Trip Computer, Android Auto, Spotify, YouTube Music, Vehicle Status, and Route Weather
                    CockpitIviGrid(
                        state = state,
                        columns = 2,
                        tileHeightDp = ((availableHeight - 134.dp) / 2f).coerceAtLeast(164.dp),
                        onCycleDriveMode = onCycleDriveMode,
                        onResetTrip = onResetTrip,
                        onAdjustTargetDistance = onAdjustTargetDistance,
                        onRequestLocationPermission = onRequestLocationPermission,
                        onRefreshWeather = onRefreshWeather,
                        onLaunchKnownApp = onLaunchKnownApp,
                        onLaunchAndroidAuto = onLaunchAndroidAuto,
                        onSetAndroidAutoFullscreen = onSetAndroidAutoFullscreen,
                        onMediaPrevious = onMediaPrevious,
                        onMediaPlayPause = onMediaPlayPause,
                        onMediaNext = onMediaNext,
                        onVolumeDown = onVolumeDown,
                        onVolumeUp = onVolumeUp,
                        onVolumeMute = onVolumeMute,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    )
                }
            }
        } else {
            // Dedicated 50/50 Horizontal Split-Screen Half Cockpit (runs beside Google Maps / Waze / Yanosik)
            val splitColumns = if (availableWidth >= 360.dp) 2 else 1
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SplitScreenHeaderCard(
                    timeText = state.timeText,
                    dateText = state.dateText,
                    displaySpeed = state.gps.displaySpeed(state.settings.speedUnit),
                    unitLabel = unitLabel,
                    hasGpsFix = state.gps.hasFix,
                    driveMode = state.settings.driveMode,
                    onCycleDriveMode = onCycleDriveMode
                )

                NavigationShortcutsPanel(
                    wazeApp = state.findApp(KnownAutoApps.WAZE),
                    yanosikApp = state.findApp(KnownAutoApps.YANOSIK),
                    googleMapsApp = state.findApp(KnownAutoApps.GOOGLE_MAPS),
                    splitScreenEnabled = state.settings.navSplitScreenEnabled,
                    onLaunchWaze = { onLaunchNavSplitScreen(KnownAutoApps.WAZE, wazeName) },
                    onLaunchYanosik = { onLaunchNavSplitScreen(KnownAutoApps.YANOSIK, yanosikName) },
                    onLaunchGoogleMaps = { onLaunchNavSplitScreen(KnownAutoApps.GOOGLE_MAPS, mapsName) }
                )

                CockpitIviGrid(
                    state = state,
                    columns = splitColumns,
                    tileHeightDp = if (splitColumns == 2) {
                        ((availableHeight - 200.dp) / 2f).coerceAtLeast(156.dp)
                    } else {
                        168.dp
                    },
                    onCycleDriveMode = onCycleDriveMode,
                    onResetTrip = onResetTrip,
                    onAdjustTargetDistance = onAdjustTargetDistance,
                    onRequestLocationPermission = onRequestLocationPermission,
                    onRefreshWeather = onRefreshWeather,
                    onLaunchKnownApp = onLaunchKnownApp,
                    onLaunchAndroidAuto = onLaunchAndroidAuto,
                    onSetAndroidAutoFullscreen = onSetAndroidAutoFullscreen,
                    onMediaPrevious = onMediaPrevious,
                    onMediaPlayPause = onMediaPlayPause,
                    onMediaNext = onMediaNext,
                    onVolumeDown = onVolumeDown,
                    onVolumeUp = onVolumeUp,
                    onVolumeMute = onVolumeMute,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                )
            }
        }
    }
}

/**
 * Jetpack Compose LazyVerticalGrid displaying rounded-corner BMW X3 F25 Amber tiles for
 * Trip Computer (GPS Distance & ETA), Spotify, YouTube Music, Vehicle Status, and Live Route Weather.
 */
@Composable
fun CockpitIviGrid(
    state: CockpitUiState,
    columns: Int,
    tileHeightDp: Dp,
    onCycleDriveMode: () -> Unit,
    onResetTrip: () -> Unit,
    onAdjustTargetDistance: (Double) -> Unit,
    onRequestLocationPermission: () -> Unit,
    onRefreshWeather: () -> Unit,
    onLaunchKnownApp: (String, String) -> Unit,
    onLaunchAndroidAuto: () -> Unit,
    onSetAndroidAutoFullscreen: (Boolean) -> Unit,
    onMediaPrevious: () -> Unit,
    onMediaPlayPause: () -> Unit,
    onMediaNext: () -> Unit,
    onVolumeDown: () -> Unit,
    onVolumeUp: () -> Unit,
    onVolumeMute: () -> Unit,
    modifier: Modifier = Modifier
) {
    val spotifyName = stringResource(R.string.app_spotify)
    val ytMusicName = stringResource(R.string.app_youtube_music)

    LazyVerticalGrid(
        columns = GridCells.Fixed(columns),
        modifier = modifier.testTag("cockpit_ivi_grid"),
        contentPadding = PaddingValues(0.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Tile 0 (Full-Span): BMW X3 F25 Trip Computer (Distance Traveled, GPS ETA, Reset)
        item(
            key = "tile_trip_computer",
            span = { GridItemSpan(maxLineSpan) }
        ) {
            TripComputerGridTile(
                state = state,
                onResetTrip = onResetTrip,
                onAdjustTargetDistance = onAdjustTargetDistance,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp)
            )
        }

        // Tile 0b (Full-Span): Android Auto Receiver (Headunit Reloaded / Carlinkit AutoKit)
        item(
            key = "tile_android_auto",
            span = { GridItemSpan(maxLineSpan) }
        ) {
            AndroidAutoGridTile(
                receiverApp = state.resolveAndroidAutoReceiver(),
                launchFullscreen = state.settings.androidAutoFullscreen,
                onToggleFullscreen = onSetAndroidAutoFullscreen,
                onLaunchAndroidAuto = onLaunchAndroidAuto,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Tile 1: Spotify Music Player
        item(key = "tile_spotify") {
            SpotifyGridTile(
                spotifyApp = state.findApp(KnownAutoApps.SPOTIFY),
                onOpenSpotify = { onLaunchKnownApp(KnownAutoApps.SPOTIFY, spotifyName) },
                onPrevious = onMediaPrevious,
                onPlayPause = onMediaPlayPause,
                onNext = onMediaNext,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(tileHeightDp)
            )
        }

        // Tile 2: YouTube Music Player & Volume Deck
        item(key = "tile_youtube_music") {
            YouTubeMusicGridTile(
                ytMusicApp = state.findApp(KnownAutoApps.YOUTUBE_MUSIC),
                device = state.device,
                onOpenYouTubeMusic = { onLaunchKnownApp(KnownAutoApps.YOUTUBE_MUSIC, ytMusicName) },
                onVolumeDown = onVolumeDown,
                onVolumeUp = onVolumeUp,
                onVolumeMute = onVolumeMute,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(tileHeightDp)
            )
        }

        // Tile 3: Vehicle & Head-Unit Status
        item(key = "tile_vehicle_status") {
            VehicleStatusGridTile(
                device = state.device,
                gps = state.gps,
                driveMode = state.settings.driveMode,
                onCycleDriveMode = onCycleDriveMode,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(tileHeightDp)
            )
        }

        // Tile 4: Live Route Weather (Open-Meteo GPS)
        item(key = "tile_weather") {
            WeatherGridTile(
                weather = state.weather,
                hasGpsPermission = state.gps.hasPermission,
                onRefreshWeather = onRefreshWeather,
                onRequestLocationPermission = onRequestLocationPermission,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(tileHeightDp)
            )
        }
    }
}
