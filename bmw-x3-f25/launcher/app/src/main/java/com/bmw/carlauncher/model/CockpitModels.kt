package com.bmw.carlauncher.model

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.ImageBitmap

enum class DriveMode {
    COMFORT,
    SPORT,
    NIGHT
}

enum class SpeedUnit(val factorFromKmh: Float) {
    KMH(1.0f),
    MPH(0.621371f)
}

enum class CockpitSection {
    DASHBOARD,
    APP_DRAWER,
    SETTINGS
}

enum class AppCategory {
    NAVIGATION,
    MEDIA,
    COMMUNICATION,
    OTHER
}

enum class DrawerFilter {
    ALL,
    NAVIGATION,
    MEDIA,
    PINNED
}

@Immutable
data class GpsTelemetry(
    val speedKmh: Float = 0f,
    val maxSpeedKmh: Float = 0f,
    val tripDistanceKm: Double = 0.0,
    val bearingDegrees: Float? = null,
    val altitudeMeters: Double? = null,
    val accuracyMeters: Float? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val hasFix: Boolean = false,
    val hasPermission: Boolean = false,
    val isGpsProviderEnabled: Boolean = true
) {
    fun displaySpeed(unit: SpeedUnit): Int = (speedKmh * unit.factorFromKmh).toInt().coerceAtLeast(0)
    fun displayMaxSpeed(unit: SpeedUnit): Int = (maxSpeedKmh * unit.factorFromKmh).toInt().coerceAtLeast(0)
    fun displayTripDistance(unit: SpeedUnit): Double = tripDistanceKm * unit.factorFromKmh

    fun compassCardinal(): String {
        val deg = bearingDegrees ?: return "--"
        val normalized = ((deg % 360f) + 360f) % 360f
        val directions = listOf("N", "NE", "E", "SE", "S", "SW", "W", "NW")
        val index = (((normalized + 22.5f) / 45f).toInt()) % directions.size
        return directions[index]
    }
}

@Immutable
data class DeviceTelemetry(
    val batteryPercent: Int = 100,
    val isCharging: Boolean = false,
    val batteryVoltageMv: Int = 0,
    val batteryTempC: Float = 0f,
    val volumePercent: Int = 50,
    val isMuted: Boolean = false
)

@Immutable
data class InstalledApp(
    val packageName: String,
    val label: String,
    val category: AppCategory,
    val icon: ImageBitmap?
)

@Immutable
data class CockpitSettings(
    val driveMode: DriveMode = DriveMode.COMFORT,
    val speedUnit: SpeedUnit = SpeedUnit.KMH,
    val maxScaleKmh: Int = 260,
    val keepScreenOn: Boolean = true,
    val navSplitScreenEnabled: Boolean = true,
    val autoSplitNavPackage: String? = null,
    val androidAutoFullscreen: Boolean = false,
    val targetTripDistanceKm: Double = 100.0,
    val nightDimmerEnabled: Boolean = false,
    val nightDimmerIntensity: Float = 0.35f,
    val preferredNavPackage: String? = null,
    val preferredMusicPackage: String? = null,
    val pinnedPackages: List<String> = emptyList()
)

@Immutable
data class WeatherTelemetry(
    val temperatureC: Double? = null,
    val apparentTempC: Double? = null,
    val windSpeedKmh: Double? = null,
    val humidityPercent: Int? = null,
    val weatherCode: Int? = null,
    val conditionLabel: String = "",
    val lastUpdatedTime: String? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

@Immutable
data class CockpitUiState(
    val timeText: String = "00:00",
    val dateText: String = "",
    val tripDurationSeconds: Long = 0L,
    val tripMovingSeconds: Long = 0L,
    val etaArrivalClockText: String? = null,
    val activeSection: CockpitSection = CockpitSection.DASHBOARD,
    val gps: GpsTelemetry = GpsTelemetry(),
    val device: DeviceTelemetry = DeviceTelemetry(),
    val weather: WeatherTelemetry = WeatherTelemetry(),
    val settings: CockpitSettings = CockpitSettings(),
    val installedApps: List<InstalledApp> = emptyList(),
    val appsLoaded: Boolean = false,
    val statusToastMessage: String? = null
) {
    fun remainingDistanceKm(): Double =
        (settings.targetTripDistanceKm - gps.tripDistanceKm).coerceAtLeast(0.0)

    fun remainingDistanceDisplay(): Double =
        remainingDistanceKm() * settings.speedUnit.factorFromKmh

    fun targetDistanceDisplay(): Double =
        settings.targetTripDistanceKm * settings.speedUnit.factorFromKmh

    fun tripProgressFraction(): Float {
        val target = settings.targetTripDistanceKm
        if (target <= 0.0) return 0f
        return (gps.tripDistanceKm / target).toFloat().coerceIn(0f, 1f)
    }

    /**
     * Real average moving speed in km/h derived from accumulated GPS trip distance
     * and moving duration, blended with instantaneous GPS speed when moving.
     */
    fun averageMovingSpeedKmh(): Float {
        if (tripMovingSeconds >= 10L && gps.tripDistanceKm >= 0.05) {
            return ((gps.tripDistanceKm / (tripMovingSeconds / 3600.0)).toFloat()).coerceIn(0f, 320f)
        }
        return gps.speedKmh
    }

    fun effectiveEtaSpeedKmh(): Float {
        val avg = averageMovingSpeedKmh()
        val live = gps.speedKmh
        return when {
            avg >= 5f && live >= 5f -> (avg * 0.6f + live * 0.4f)
            live >= 5f -> live
            avg >= 5f -> avg
            else -> 0f
        }
    }

    /**
     * Estimated minutes remaining to destination based on real GPS speed & distance.
     * Returns null when no movement speed has been measured yet.
     */
    fun estimatedMinutesToDestination(): Long? {
        val remaining = remainingDistanceKm()
        if (remaining <= 0.05) return 0L
        val speedKmh = effectiveEtaSpeedKmh()
        if (speedKmh < 3f) return null
        return ((remaining / speedKmh) * 60.0).toLong().coerceAtLeast(1L)
    }

    fun resolveNavApp(): InstalledApp? {
        val preferred = settings.preferredNavPackage
        if (preferred != null) {
            installedApps.firstOrNull { it.packageName == preferred }?.let { return it }
        }
        return installedApps.firstOrNull { it.category == AppCategory.NAVIGATION }
    }

    fun resolveMusicApp(): InstalledApp? {
        val preferred = settings.preferredMusicPackage
        if (preferred != null) {
            installedApps.firstOrNull { it.packageName == preferred }?.let { return it }
        }
        return installedApps.firstOrNull { it.category == AppCategory.MEDIA }
    }

    fun resolvePinnedApps(): List<InstalledApp> {
        val appByPkg = installedApps.associateBy { it.packageName }
        val explicit = settings.pinnedPackages.mapNotNull { appByPkg[it] }
        if (explicit.isNotEmpty()) return explicit.take(6)
        return installedApps
            .sortedBy {
                when (it.category) {
                    AppCategory.NAVIGATION -> 0
                    AppCategory.MEDIA -> 1
                    AppCategory.COMMUNICATION -> 2
                    AppCategory.OTHER -> 3
                }
            }
            .take(6)
    }

    fun findApp(packageName: String): InstalledApp? =
        installedApps.firstOrNull { it.packageName == packageName }

    fun resolveAndroidAutoReceiver(): InstalledApp? {
        for (pkg in KnownAutoApps.ANDROID_AUTO_RECEIVERS) {
            installedApps.firstOrNull { it.packageName == pkg }?.let { return it }
        }
        return installedApps.firstOrNull { app ->
            val p = app.packageName.lowercase()
            val l = app.label.lowercase()
            p.contains("headunit") || l.contains("headunit reloaded") ||
                l.contains("autokit") || l.contains("zlink") || l.contains("carbitlink")
        }
    }
}

object KnownAutoApps {
    const val WAZE = "com.waze"
    const val YANOSIK = "pl.neptis.yanosik.mobi.android"
    const val GOOGLE_MAPS = "com.google.android.apps.maps"
    const val SPOTIFY = "com.spotify.music"
    const val YOUTUBE_MUSIC = "com.google.android.apps.youtube.music"

    // Android Auto Head-Unit Receiver apps for running phone Android Auto on Galaxy Tab A11
    const val HEADUNIT_RELOADED = "gb.xxy.hr"
    const val HEADUNIT_RELOADED_TRIAL = "gb.xxy.trial"
    const val CARLINKIT_AUTOKIT = "cn.manstep.phonemirrorBox"
    const val ZLINK = "com.zjinnova.zlink"
    const val ZLINK5 = "com.zjinnova.zlink5"
    const val CARBIT_LINK = "com.carbit.link"
    const val ANDROID_AUTO_AUTO_DETECT = "__android_auto_receiver__"

    val ANDROID_AUTO_RECEIVERS = listOf(
        HEADUNIT_RELOADED,
        HEADUNIT_RELOADED_TRIAL,
        CARLINKIT_AUTOKIT,
        ZLINK5,
        ZLINK,
        CARBIT_LINK
    )
}

