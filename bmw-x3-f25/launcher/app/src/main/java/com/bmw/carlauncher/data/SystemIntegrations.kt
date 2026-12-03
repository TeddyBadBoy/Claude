package com.bmw.carlauncher.data

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.app.ActivityOptions
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.media.AudioManager
import android.net.Uri
import android.os.BatteryManager
import android.os.Build
import android.os.Bundle
import android.os.Looper
import android.os.SystemClock
import android.provider.Settings
import android.view.KeyEvent
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.toBitmap
import com.bmw.carlauncher.model.AppCategory
import com.bmw.carlauncher.model.CockpitSettings
import com.bmw.carlauncher.model.DeviceTelemetry
import com.bmw.carlauncher.model.DriveMode
import com.bmw.carlauncher.model.GpsTelemetry
import com.bmw.carlauncher.model.InstalledApp
import com.bmw.carlauncher.model.SpeedUnit
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationAvailability
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext

class CockpitPreferencesStore(context: Context) {
    private val prefs = context.getSharedPreferences("bmw_amber_cockpit_prefs", Context.MODE_PRIVATE)

    fun load(): CockpitSettings {
        val modeName = prefs.getString(KEY_DRIVE_MODE, DriveMode.COMFORT.name) ?: DriveMode.COMFORT.name
        val unitName = prefs.getString(KEY_SPEED_UNIT, SpeedUnit.KMH.name) ?: SpeedUnit.KMH.name
        val pinnedRaw = prefs.getString(KEY_PINNED_APPS, "") ?: ""
        val pinned = pinnedRaw.split(",").map { it.trim() }.filter { it.isNotEmpty() }

        return CockpitSettings(
            driveMode = runCatching { DriveMode.valueOf(modeName) }.getOrDefault(DriveMode.COMFORT),
            speedUnit = runCatching { SpeedUnit.valueOf(unitName) }.getOrDefault(SpeedUnit.KMH),
            maxScaleKmh = prefs.getInt(KEY_MAX_SCALE, 260).coerceIn(200, 280),
            keepScreenOn = prefs.getBoolean(KEY_KEEP_SCREEN_ON, true),
            navSplitScreenEnabled = prefs.getBoolean(KEY_NAV_SPLIT_SCREEN, true),
            autoSplitNavPackage = prefs.getString(KEY_AUTO_SPLIT_NAV_PKG, null),
            androidAutoFullscreen = prefs.getBoolean(KEY_AA_FULLSCREEN, false),
            targetTripDistanceKm = prefs.getFloat(KEY_TARGET_TRIP_KM, 100f).toDouble().coerceIn(5.0, 2000.0),
            nightDimmerEnabled = prefs.getBoolean(KEY_NIGHT_DIMMER, false),
            nightDimmerIntensity = prefs.getFloat(KEY_DIMMER_INTENSITY, 0.35f).coerceIn(0.1f, 0.75f),
            preferredNavPackage = prefs.getString(KEY_NAV_PKG, null),
            preferredMusicPackage = prefs.getString(KEY_MUSIC_PKG, null),
            pinnedPackages = pinned
        )
    }

    fun save(settings: CockpitSettings) {
        prefs.edit()
            .putString(KEY_DRIVE_MODE, settings.driveMode.name)
            .putString(KEY_SPEED_UNIT, settings.speedUnit.name)
            .putInt(KEY_MAX_SCALE, settings.maxScaleKmh)
            .putBoolean(KEY_KEEP_SCREEN_ON, settings.keepScreenOn)
            .putBoolean(KEY_NAV_SPLIT_SCREEN, settings.navSplitScreenEnabled)
            .putString(KEY_AUTO_SPLIT_NAV_PKG, settings.autoSplitNavPackage)
            .putBoolean(KEY_AA_FULLSCREEN, settings.androidAutoFullscreen)
            .putFloat(KEY_TARGET_TRIP_KM, settings.targetTripDistanceKm.toFloat())
            .putBoolean(KEY_NIGHT_DIMMER, settings.nightDimmerEnabled)
            .putFloat(KEY_DIMMER_INTENSITY, settings.nightDimmerIntensity)
            .putString(KEY_NAV_PKG, settings.preferredNavPackage)
            .putString(KEY_MUSIC_PKG, settings.preferredMusicPackage)
            .putString(KEY_PINNED_APPS, settings.pinnedPackages.joinToString(","))
            .apply()
    }

    private companion object {
        const val KEY_DRIVE_MODE = "drive_mode"
        const val KEY_SPEED_UNIT = "speed_unit"
        const val KEY_MAX_SCALE = "max_scale_kmh"
        const val KEY_KEEP_SCREEN_ON = "keep_screen_on"
        const val KEY_NAV_SPLIT_SCREEN = "nav_split_screen"
        const val KEY_AUTO_SPLIT_NAV_PKG = "auto_split_nav_pkg"
        const val KEY_AA_FULLSCREEN = "aa_launch_fullscreen"
        const val KEY_TARGET_TRIP_KM = "target_trip_km"
        const val KEY_NIGHT_DIMMER = "night_dimmer"
        const val KEY_DIMMER_INTENSITY = "dimmer_intensity"
        const val KEY_NAV_PKG = "preferred_nav_pkg"
        const val KEY_MUSIC_PKG = "preferred_music_pkg"
        const val KEY_PINNED_APPS = "pinned_pkgs"
    }
}

class GpsTelemetryTracker(private val context: Context) {
    private val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    private val fusedLocationClient: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context)

    private val _telemetry = MutableStateFlow(GpsTelemetry())
    val telemetry: StateFlow<GpsTelemetry> = _telemetry.asStateFlow()

    private var lastTripLocation: Location? = null
    private var isFusedListening = false
    private var isLegacyListening = false

    private val fusedLocationRequest: LocationRequest = LocationRequest.Builder(
        Priority.PRIORITY_HIGH_ACCURACY,
        500L
    )
        .setMinUpdateIntervalMillis(250L)
        .setWaitForAccurateLocation(false)
        .build()

    private val fusedLocationCallback = object : LocationCallback() {
        override fun onLocationResult(result: LocationResult) {
            result.lastLocation?.let { processLocation(it) }
        }

        override fun onLocationAvailability(availability: LocationAvailability) {
            refreshProviderState()
            if (!availability.isLocationAvailable) {
                _telemetry.update { it.copy(hasFix = false) }
            }
        }
    }

    private val legacyLocationListener = object : LocationListener {
        override fun onLocationChanged(location: Location) {
            processLocation(location)
        }

        override fun onProviderEnabled(provider: String) {
            refreshProviderState()
        }

        override fun onProviderDisabled(provider: String) {
            refreshProviderState()
        }

        @Deprecated("Deprecated in Android API 29")
        override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {
            // Legacy callback required for API 24-28 compatibility
        }
    }

    fun hasLocationPermission(): Boolean {
        val fine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    @SuppressLint("MissingPermission")
    fun start() {
        val granted = hasLocationPermission()
        val gpsEnabled = runCatching {
            locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)
        }.getOrDefault(false)

        _telemetry.update { it.copy(hasPermission = granted, isGpsProviderEnabled = gpsEnabled) }

        if (!granted || isFusedListening || isLegacyListening) return

        // Primary real-time automotive GPS stream via Google Play Services FusedLocationProviderClient
        val fusedStarted = runCatching {
            fusedLocationClient.lastLocation.addOnSuccessListener { last ->
                if (last != null) {
                    _telemetry.update { current ->
                        current.copy(
                            latitude = last.latitude,
                            longitude = last.longitude,
                            altitudeMeters = if (last.hasAltitude()) last.altitude else current.altitudeMeters,
                            accuracyMeters = if (last.hasAccuracy()) last.accuracy else current.accuracyMeters
                        )
                    }
                }
            }
            fusedLocationClient.requestLocationUpdates(
                fusedLocationRequest,
                fusedLocationCallback,
                Looper.getMainLooper()
            )
            isFusedListening = true
            true
        }.getOrDefault(false)

        // Fallback to Android framework LocationManager if Play Services is unavailable
        if (!fusedStarted) {
            runCatching {
                if (locationManager.allProviders.contains(LocationManager.GPS_PROVIDER)) {
                    locationManager.requestLocationUpdates(
                        LocationManager.GPS_PROVIDER,
                        500L,
                        0f,
                        legacyLocationListener,
                        Looper.getMainLooper()
                    )
                    isLegacyListening = true
                }
            }
        }
    }

    fun stop() {
        if (isFusedListening) {
            runCatching { fusedLocationClient.removeLocationUpdates(fusedLocationCallback) }
            isFusedListening = false
        }
        if (isLegacyListening) {
            runCatching { locationManager.removeUpdates(legacyLocationListener) }
            isLegacyListening = false
        }
    }

    fun resetTrip() {
        lastTripLocation = null
        _telemetry.update { it.copy(maxSpeedKmh = 0f, tripDistanceKm = 0.0) }
    }

    private fun refreshProviderState() {
        val gpsEnabled = runCatching {
            locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)
        }.getOrDefault(false)
        _telemetry.update { it.copy(isGpsProviderEnabled = gpsEnabled) }
    }

    private fun processLocation(location: Location) {
        val rawKmh = if (location.hasSpeed()) location.speed * 3.6f else 0f
        val filteredKmh = if (rawKmh < 1.8f) 0f else rawKmh

        var addedDistanceKm = 0.0
        val prev = lastTripLocation
        if (location.accuracy <= 45f) {
            if (prev != null) {
                val deltaMeters = prev.distanceTo(location)
                val elapsedSec = ((location.elapsedRealtimeNanos - prev.elapsedRealtimeNanos) / 1_000_000_000.0)
                    .coerceAtLeast(0.1)
                val impliedSpeedMs = deltaMeters / elapsedSec

                when {
                    // Huge GPS jump (cold-start fix, tunnel exit, or glitch): re-anchor without adding bogus distance
                    deltaMeters > 2500f || impliedSpeedMs > 95.0 -> {
                        lastTripLocation = location
                    }
                    // Valid automotive motion: accumulate distance and advance anchor
                    filteredKmh >= 2.0f && deltaMeters >= 1.5f -> {
                        addedDistanceKm = deltaMeters / 1000.0
                        lastTripLocation = location
                    }
                    // Stationary: keep anchor fresh so departure starts cleanly
                    filteredKmh < 2.0f -> {
                        lastTripLocation = location
                    }
                }
            } else {
                lastTripLocation = location
            }
        }

        _telemetry.update { current ->
            current.copy(
                speedKmh = filteredKmh,
                maxSpeedKmh = maxOf(current.maxSpeedKmh, filteredKmh),
                tripDistanceKm = current.tripDistanceKm + addedDistanceKm,
                bearingDegrees = if (location.hasBearing() && filteredKmh > 2.5f) {
                    location.bearing
                } else {
                    current.bearingDegrees ?: if (location.hasBearing()) location.bearing else null
                },
                altitudeMeters = if (location.hasAltitude()) location.altitude else current.altitudeMeters,
                accuracyMeters = if (location.hasAccuracy()) location.accuracy else current.accuracyMeters,
                latitude = location.latitude,
                longitude = location.longitude,
                hasFix = true,
                hasPermission = true,
                isGpsProviderEnabled = true
            )
        }
    }
}

class DeviceTelemetryMonitor(private val context: Context) {
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val _telemetry = MutableStateFlow(DeviceTelemetry())
    val telemetry: StateFlow<DeviceTelemetry> = _telemetry.asStateFlow()

    private var isRegistered = false

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(ctx: Context?, intent: Intent?) {
            when (intent?.action) {
                Intent.ACTION_BATTERY_CHANGED -> parseBatteryIntent(intent)
                "android.media.VOLUME_CHANGED_ACTION" -> refreshVolume()
            }
        }
    }

    fun start() {
        if (isRegistered) return
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_BATTERY_CHANGED)
            addAction("android.media.VOLUME_CHANGED_ACTION")
        }
        val stickyBattery = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            @Suppress("UnspecifiedRegisterReceiverFlag")
            context.registerReceiver(receiver, filter)
        }
        stickyBattery?.let { parseBatteryIntent(it) }
        refreshVolume()
        isRegistered = true
    }

    fun stop() {
        if (!isRegistered) return
        runCatching { context.unregisterReceiver(receiver) }
        isRegistered = false
    }

    fun adjustMusicVolume(direction: Int) {
        audioManager.adjustStreamVolume(
            AudioManager.STREAM_MUSIC,
            direction,
            0
        )
        refreshVolume()
    }

    fun toggleMute() {
        val currentMuted = _telemetry.value.isMuted
        val direction = if (currentMuted) AudioManager.ADJUST_UNMUTE else AudioManager.ADJUST_MUTE
        audioManager.adjustStreamVolume(AudioManager.STREAM_MUSIC, direction, 0)
        refreshVolume()
    }

    fun dispatchMediaKey(keyCode: Int) {
        val eventTime = SystemClock.uptimeMillis()
        audioManager.dispatchMediaKeyEvent(KeyEvent(eventTime, eventTime, KeyEvent.ACTION_DOWN, keyCode, 0))
        audioManager.dispatchMediaKeyEvent(KeyEvent(eventTime, eventTime, KeyEvent.ACTION_UP, keyCode, 0))
    }

    private fun refreshVolume() {
        val maxVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val curVol = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
        val pct = ((curVol.toFloat() / maxVol.toFloat()) * 100f).toInt().coerceIn(0, 100)
        _telemetry.update { it.copy(volumePercent = pct, isMuted = curVol == 0) }
    }

    private fun parseBatteryIntent(intent: Intent) {
        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100).coerceAtLeast(1)
        val pct = if (level >= 0) ((level * 100f) / scale).toInt().coerceIn(0, 100) else 100
        val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL
        val voltageMv = intent.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0)
        val tempTenths = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0)
        _telemetry.update {
            it.copy(
                batteryPercent = pct,
                isCharging = isCharging,
                batteryVoltageMv = voltageMv,
                batteryTempC = tempTenths / 10f
            )
        }
    }
}

class InstalledAppsRepository(private val context: Context) {
    private val pm = context.packageManager

    suspend fun loadInstalledApps(): List<InstalledApp> = withContext(Dispatchers.IO) {
        val launcherIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val activities = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(launcherIntent, PackageManager.ResolveInfoFlags.of(0L))
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(launcherIntent, 0)
        }

        val selfPackage = context.packageName
        activities
            .asSequence()
            .filter { it.activityInfo.packageName != selfPackage }
            .distinctBy { it.activityInfo.packageName }
            .map { info ->
                val pkg = info.activityInfo.packageName
                val label = info.loadLabel(pm)?.toString()?.trim().orEmpty().ifEmpty { pkg }
                val iconBitmap = runCatching {
                    info.loadIcon(pm).toBitmap(width = 96, height = 96).asImageBitmap()
                }.getOrNull()
                InstalledApp(
                    packageName = pkg,
                    label = label,
                    category = categorizePackage(pkg, label),
                    icon = iconBitmap
                )
            }
            .sortedBy { it.label.lowercase() }
            .toList()
    }

    fun launchPackage(packageName: String): Boolean {
        val intent = pm.getLaunchIntentForPackage(packageName) ?: return false
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    /**
     * Launches a navigation app (Google Maps, Waze, Yanosik) in Android 50/50 Split-Screen
     * side-by-side with the Car Launcher using FLAG_ACTIVITY_LAUNCH_ADJACENT from the
     * calling Activity context (required by Android / Samsung One UI multi-window).
     */
    fun launchPackageInSplitScreen(activity: Activity, packageName: String): Boolean {
        val intent = pm.getLaunchIntentForPackage(packageName) ?: return false
        intent.addFlags(
            Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_LAUNCH_ADJACENT
        )
        return runCatching {
            val options = ActivityOptions.makeBasic()
            activity.startActivity(intent, options.toBundle())
            true
        }.getOrElse {
            launchPackage(packageName)
        }
    }

    fun launchDialer(): Boolean {
        val intent = Intent(Intent.ACTION_DIAL).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun launchDialerInSplitScreen(activity: Activity): Boolean {
        val intent = Intent(Intent.ACTION_DIAL).apply {
            addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_LAUNCH_ADJACENT
            )
        }
        return runCatching {
            val options = ActivityOptions.makeBasic()
            activity.startActivity(intent, options.toBundle())
            true
        }.getOrElse {
            launchDialer()
        }
    }

    fun openHomeLauncherSettings(): Boolean {
        val intent = Intent(Settings.ACTION_HOME_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun openPlayStoreForPackage(packageName: String): Boolean {
        val marketIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("market://details?id=$packageName")
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val openedMarket = runCatching {
            context.startActivity(marketIntent)
            true
        }.getOrDefault(false)
        if (openedMarket) return true

        val webIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("https://play.google.com/store/apps/details?id=$packageName")
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            context.startActivity(webIntent)
            true
        }.getOrDefault(false)
    }

    private fun categorizePackage(pkg: String, label: String): AppCategory {
        val p = pkg.lowercase()
        val l = label.lowercase()
        return when {
            NAV_KEYWORDS.any { p.contains(it) || l.contains(it) } -> AppCategory.NAVIGATION
            MEDIA_KEYWORDS.any { p.contains(it) || l.contains(it) } -> AppCategory.MEDIA
            COMM_KEYWORDS.any { p.contains(it) || l.contains(it) } -> AppCategory.COMMUNICATION
            else -> AppCategory.OTHER
        }
    }

    private companion object {
        val NAV_KEYWORDS = listOf(
            "maps", "waze", "yanosik", "tomtom", "osmand", "automapa", "sygic",
            "here", "navigon", "naviexpert", "komoot", "mapy.cz",
            "headunit", "gb.xxy.hr", "autokit", "manstep", "zlink", "carbit"
        )
        val MEDIA_KEYWORDS = listOf(
            "spotify", "music", "tidal", "deezer", "soundcloud", "poweramp",
            "radio", "tunein", "audible", "podcast", "vlc", "aimp", "neutron",
            "audiobook", "youtube", "plex", "rmf", "openfm", "empikgo"
        )
        val COMM_KEYWORDS = listOf(
            "dialer", "phone", "telecom", "contacts", "whatsapp", "telegram", "messenger"
        )
    }
}

class OpenMeteoWeatherRepository {

    suspend fun fetchCurrentWeather(
        latitude: Double,
        longitude: Double,
        updatedTimeLabel: String
    ): com.bmw.carlauncher.model.WeatherTelemetry = withContext(Dispatchers.IO) {
        val urlStr =
            "https://api.open-meteo.com/v1/forecast" +
                "?latitude=$latitude&longitude=$longitude" +
                "&current=temperature_2m,relative_humidity_2m,apparent_temperature,weather_code,wind_speed_10m" +
                "&timezone=auto"
        var connection: java.net.HttpURLConnection? = null
        try {
            val url = java.net.URL(urlStr)
            connection = (url.openConnection() as java.net.HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 6000
                readTimeout = 6000
                setRequestProperty("Accept", "application/json")
            }
            val code = connection.responseCode
            if (code != java.net.HttpURLConnection.HTTP_OK) {
                return@withContext com.bmw.carlauncher.model.WeatherTelemetry(
                    errorMessage = "HTTP $code"
                )
            }
            val body = connection.inputStream.bufferedReader().use { it.readText() }
            val current = org.json.JSONObject(body).getJSONObject("current")
            val tempC = current.optDouble("temperature_2m", Double.NaN).takeIf { !it.isNaN() }
            val feelsC = current.optDouble("apparent_temperature", Double.NaN).takeIf { !it.isNaN() }
            val wind = current.optDouble("wind_speed_10m", Double.NaN).takeIf { !it.isNaN() }
            val humidity = if (current.has("relative_humidity_2m")) current.optInt("relative_humidity_2m") else null
            val wmoCode = if (current.has("weather_code")) current.optInt("weather_code") else null

            com.bmw.carlauncher.model.WeatherTelemetry(
                temperatureC = tempC,
                apparentTempC = feelsC,
                windSpeedKmh = wind,
                humidityPercent = humidity,
                weatherCode = wmoCode,
                conditionLabel = mapWmoCodeToPolish(wmoCode),
                lastUpdatedTime = updatedTimeLabel,
                isLoading = false,
                errorMessage = null
            )
        } catch (e: Exception) {
            com.bmw.carlauncher.model.WeatherTelemetry(
                isLoading = false,
                errorMessage = e.localizedMessage ?: "Błąd sieci"
            )
        } finally {
            connection?.disconnect()
        }
    }

    private fun mapWmoCodeToPolish(code: Int?): String = when (code) {
        0 -> "Bezchmurnie"
        1 -> "Lekkie zachmurzenie"
        2 -> "Częściowo pochmurno"
        3 -> "Pochmurno"
        45, 48 -> "Mgła"
        51, 53, 55 -> "Mżawka"
        56, 57 -> "Marznąca mżawka"
        61, 63, 65 -> "Deszcz"
        66, 67 -> "Marznący deszcz"
        71, 73, 75 -> "Opady śniegu"
        77 -> "Śnieg ziarnisty"
        80, 81, 82 -> "Przelotny deszcz"
        85, 86 -> "Przelotny śnieg"
        95 -> "Burza"
        96, 99 -> "Burza z gradem"
        else -> "Brak danych"
    }
}

