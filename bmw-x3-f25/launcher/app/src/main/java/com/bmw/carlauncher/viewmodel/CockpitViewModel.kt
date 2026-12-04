package com.bmw.carlauncher.viewmodel

import android.app.Activity
import android.app.Application
import android.media.AudioManager
import android.view.KeyEvent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.bmw.carlauncher.data.CockpitPreferencesStore
import com.bmw.carlauncher.data.DeviceTelemetryMonitor
import com.bmw.carlauncher.data.GpsTelemetryTracker
import com.bmw.carlauncher.data.InstalledAppsRepository
import com.bmw.carlauncher.model.CockpitSection
import com.bmw.carlauncher.model.CockpitSettings
import com.bmw.carlauncher.model.CockpitUiState
import com.bmw.carlauncher.model.DriveMode
import com.bmw.carlauncher.model.SpeedUnit
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CockpitViewModel(application: Application) : AndroidViewModel(application) {

    private val preferencesStore = CockpitPreferencesStore(application)
    private val gpsTracker = GpsTelemetryTracker(application)
    private val deviceMonitor = DeviceTelemetryMonitor(application)
    private val appsRepository = InstalledAppsRepository(application)
    private val weatherRepository = com.bmw.carlauncher.data.OpenMeteoWeatherRepository()

    private val _uiState = MutableStateFlow(
        CockpitUiState(settings = preferencesStore.load())
    )
    val uiState: StateFlow<CockpitUiState> = _uiState.asStateFlow()

    private var tripStartMillis = System.currentTimeMillis()
    private var lastWeatherFetchMillis = 0L
    private val timeFormatter = SimpleDateFormat("HH:mm", Locale.getDefault())
    private val dateFormatter = SimpleDateFormat("EEE, dd MMM", Locale("pl", "PL"))

    init {
        observeSystemStreams()
        startClockTicker()
        refreshInstalledApps()
    }

    private fun observeSystemStreams() {
        viewModelScope.launch {
            gpsTracker.telemetry.collect { gps ->
                _uiState.update { it.copy(gps = gps) }
                val lat = gps.latitude
                val lon = gps.longitude
                val now = System.currentTimeMillis()
                if (lat != null && lon != null && (now - lastWeatherFetchMillis > 10 * 60 * 1000L || _uiState.value.weather.temperatureC == null)) {
                    fetchWeatherForCoords(lat, lon)
                }
            }
        }
        viewModelScope.launch {
            deviceMonitor.telemetry.collect { device ->
                _uiState.update { it.copy(device = device) }
            }
        }
    }

    fun refreshWeather() {
        val gps = _uiState.value.gps
        val lat = gps.latitude
        val lon = gps.longitude
        if (lat != null && lon != null) {
            fetchWeatherForCoords(lat, lon)
        } else {
            showTransientStatus("Oczekiwanie na lokalizację GPS dla pogody")
        }
    }

    private fun fetchWeatherForCoords(lat: Double, lon: Double) {
        if (_uiState.value.weather.isLoading) return
        lastWeatherFetchMillis = System.currentTimeMillis()
        _uiState.update { it.copy(weather = it.weather.copy(isLoading = true, errorMessage = null)) }
        viewModelScope.launch {
            val timestamp = timeFormatter.format(Date())
            val result = weatherRepository.fetchCurrentWeather(lat, lon, timestamp)
            _uiState.update { it.copy(weather = result) }
        }
    }

    private fun startClockTicker() {
        viewModelScope.launch {
            while (isActive) {
                val now = System.currentTimeMillis()
                val date = Date(now)
                val elapsedSec = ((now - tripStartMillis) / 1000L).coerceAtLeast(0L)
                _uiState.update { current ->
                    val nextMovingSec = if (current.gps.speedKmh >= 3.0f) {
                        current.tripMovingSeconds + 1L
                    } else {
                        current.tripMovingSeconds
                    }
                    val updated = current.copy(
                        timeText = timeFormatter.format(date),
                        dateText = dateFormatter.format(date).uppercase(Locale("pl", "PL")),
                        tripDurationSeconds = elapsedSec,
                        tripMovingSeconds = nextMovingSec
                    )
                    val etaMins = updated.estimatedMinutesToDestination()
                    val etaClock = etaMins?.let { mins ->
                        timeFormatter.format(Date(now + mins * 60_000L))
                    }
                    updated.copy(etaArrivalClockText = etaClock)
                }
                delay(1000L)
            }
        }
    }

    fun onStartTelemetry() {
        gpsTracker.start()
        deviceMonitor.start()
    }

    fun onStopTelemetry() {
        gpsTracker.stop()
        deviceMonitor.stop()
    }

    fun onLocationPermissionResult() {
        gpsTracker.start()
    }

    fun refreshInstalledApps() {
        viewModelScope.launch {
            val apps = appsRepository.loadInstalledApps()
            _uiState.update { it.copy(installedApps = apps, appsLoaded = true) }
        }
    }

    fun openSection(section: CockpitSection) {
        _uiState.update { it.copy(activeSection = section) }
    }

    fun resetTripComputer() {
        tripStartMillis = System.currentTimeMillis()
        gpsTracker.resetTrip()
        _uiState.update {
            it.copy(
                tripDurationSeconds = 0L,
                tripMovingSeconds = 0L,
                etaArrivalClockText = null
            )
        }
        showTransientStatus("Komputer podróży wyzerowany — nowa trasa")
    }

    fun adjustTargetTripDistance(deltaKm: Double) {
        updateSettings { current ->
            val nextTarget = (current.targetTripDistanceKm + deltaKm).coerceIn(10.0, 2000.0)
            current.copy(targetTripDistanceKm = nextTarget)
        }
    }

    fun cycleDriveMode() {
        val next = when (_uiState.value.settings.driveMode) {
            DriveMode.COMFORT -> DriveMode.SPORT
            DriveMode.SPORT -> DriveMode.NIGHT
            DriveMode.NIGHT -> DriveMode.COMFORT
        }
        setDriveMode(next)
    }

    fun setDriveMode(mode: DriveMode) {
        updateSettings {
            it.copy(
                driveMode = mode,
                nightDimmerEnabled = if (mode == DriveMode.NIGHT) true else it.nightDimmerEnabled
            )
        }
    }

    fun setSpeedUnit(unit: SpeedUnit) {
        updateSettings { it.copy(speedUnit = unit) }
    }

    fun setMaxScaleKmh(scale: Int) {
        updateSettings { it.copy(maxScaleKmh = scale.coerceIn(200, 280)) }
    }

    fun setKeepScreenOn(enabled: Boolean) {
        updateSettings { it.copy(keepScreenOn = enabled) }
    }

    fun setNavSplitScreenEnabled(enabled: Boolean) {
        updateSettings { it.copy(navSplitScreenEnabled = enabled) }
    }

    fun setAutoSplitNavPackage(packageName: String?) {
        updateSettings { it.copy(autoSplitNavPackage = packageName) }
    }

    fun setAndroidAutoFullscreen(fullscreen: Boolean) {
        updateSettings { it.copy(androidAutoFullscreen = fullscreen) }
    }

    fun toggleNightDimmer() {
        updateSettings { it.copy(nightDimmerEnabled = !it.nightDimmerEnabled) }
    }

    fun setNightDimmerIntensity(alpha: Float) {
        updateSettings { it.copy(nightDimmerIntensity = alpha.coerceIn(0.1f, 0.75f)) }
    }

    fun setPreferredNavApp(packageName: String?) {
        updateSettings { it.copy(preferredNavPackage = packageName) }
    }

    fun setPreferredMusicApp(packageName: String?) {
        updateSettings { it.copy(preferredMusicPackage = packageName) }
    }

    fun togglePinnedApp(packageName: String) {
        updateSettings { current ->
            val updated = if (current.pinnedPackages.contains(packageName)) {
                current.pinnedPackages - packageName
            } else {
                (current.pinnedPackages + packageName).takeLast(6)
            }
            current.copy(pinnedPackages = updated)
        }
    }

    fun launchApp(activity: Activity, packageName: String) {
        val useSplit = _uiState.value.settings.navSplitScreenEnabled
        val launched = if (useSplit) {
            appsRepository.launchPackageInSplitScreen(activity, packageName)
        } else {
            appsRepository.launchPackage(packageName)
        }
        if (launched) {
            _uiState.update { it.copy(activeSection = CockpitSection.DASHBOARD) }
        } else {
            showTransientStatus("Nie udało się uruchomić aplikacji")
        }
    }

    fun launchKnownApp(activity: Activity, packageName: String, displayName: String) {
        val useSplit = _uiState.value.settings.navSplitScreenEnabled
        val launched = if (useSplit) {
            appsRepository.launchPackageInSplitScreen(activity, packageName)
        } else {
            appsRepository.launchPackage(packageName)
        }
        if (launched) {
            _uiState.update { it.copy(activeSection = CockpitSection.DASHBOARD) }
        } else {
            showTransientStatus("Aplikacja $displayName nie jest zainstalowana na tablecie")
        }
    }

    fun launchNavigationInSplitScreen(activity: Activity, packageName: String, displayName: String) {
        launchKnownApp(activity, packageName, displayName)
    }

    /**
     * Launches the installed Android Auto Head-Unit Receiver (Headunit Reloaded, Carlinkit AutoKit,
     * ZLink, or CarbitLink) in either 50/50 horizontal split-screen alongside Amber Cockpit or
     * fullscreen according to user preference. If no receiver is installed yet, opens Google Play
     * directly to Headunit Reloaded (gb.xxy.hr).
     */
    fun launchAndroidAutoReceiver(activity: Activity, forceFullscreen: Boolean? = null) {
        val state = _uiState.value
        val receiver = state.resolveAndroidAutoReceiver()
        if (receiver == null) {
            appsRepository.openPlayStoreForPackage(com.bmw.carlauncher.model.KnownAutoApps.HEADUNIT_RELOADED)
            showTransientStatus("Zainstaluj Headunit Reloaded (HUR) lub AutoKit, aby odbierać Android Auto")
            return
        }

        val launchFullscreen = forceFullscreen ?: (state.settings.androidAutoFullscreen || !state.settings.navSplitScreenEnabled)
        val launched = if (launchFullscreen) {
            appsRepository.launchPackage(receiver.packageName)
        } else {
            appsRepository.launchPackageInSplitScreen(activity, receiver.packageName)
        }

        if (launched) {
            _uiState.update { it.copy(activeSection = CockpitSection.DASHBOARD) }
        } else {
            showTransientStatus("Nie udało się uruchomić ${receiver.label}")
        }
    }

    fun launchPreferredNavigation(activity: Activity) {
        val navApp = _uiState.value.resolveNavApp()
        if (navApp != null) {
            launchKnownApp(activity, navApp.packageName, navApp.label)
        } else {
            openSection(CockpitSection.APP_DRAWER)
        }
    }

    fun launchPreferredMusic(activity: Activity) {
        val musicApp = _uiState.value.resolveMusicApp()
        if (musicApp != null) {
            launchKnownApp(activity, musicApp.packageName, musicApp.label)
        } else {
            openSection(CockpitSection.APP_DRAWER)
        }
    }

    fun launchDialer(activity: Activity) {
        val useSplit = _uiState.value.settings.navSplitScreenEnabled
        val launched = if (useSplit) {
            appsRepository.launchDialerInSplitScreen(activity)
        } else {
            appsRepository.launchDialer()
        }
        if (!launched) {
            showTransientStatus("Brak aplikacji Telefon na urządzeniu")
        }
    }

    fun openHomeLauncherSettings() {
        appsRepository.openHomeLauncherSettings()
    }

    fun mediaPrevious() = deviceMonitor.dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_PREVIOUS)
    fun mediaPlayPause() = deviceMonitor.dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
    fun mediaNext() = deviceMonitor.dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_NEXT)

    fun volumeUp() = deviceMonitor.adjustMusicVolume(AudioManager.ADJUST_RAISE)
    fun volumeDown() = deviceMonitor.adjustMusicVolume(AudioManager.ADJUST_LOWER)
    fun volumeToggleMute() = deviceMonitor.toggleMute()

    fun clearStatusToast() {
        _uiState.update { it.copy(statusToastMessage = null) }
    }

    private fun showTransientStatus(message: String) {
        _uiState.update { it.copy(statusToastMessage = message) }
        viewModelScope.launch {
            delay(2500L)
            _uiState.update { current ->
                if (current.statusToastMessage == message) current.copy(statusToastMessage = null) else current
            }
        }
    }

    private fun updateSettings(transform: (CockpitSettings) -> CockpitSettings) {
        val next = transform(_uiState.value.settings)
        preferencesStore.save(next)
        _uiState.update { it.copy(settings = next) }
    }

    override fun onCleared() {
        super.onCleared()
        gpsTracker.stop()
        deviceMonitor.stop()
    }
}
