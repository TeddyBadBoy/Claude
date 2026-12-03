package com.bmw.carlauncher.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.GpsNotFixed
import androidx.compose.material.icons.rounded.Refresh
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bmw.carlauncher.model.DriveMode
import com.bmw.carlauncher.model.GpsTelemetry
import com.bmw.carlauncher.model.SpeedUnit
import com.bmw.carlauncher.theme.ChakraPetchFamily
import com.bmw.carlauncher.theme.LocalCockpitColors
import com.example.R
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

@Composable
fun AmberSpeedometerCard(
    gps: GpsTelemetry,
    speedUnit: SpeedUnit,
    maxScaleKmh: Int,
    driveMode: DriveMode,
    tripDurationSeconds: Long,
    onResetTrip: () -> Unit,
    onRequestLocationPermission: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCockpitColors.current
    val displaySpeed = gps.displaySpeed(speedUnit)
    val maxScaleDisplayed = (maxScaleKmh * speedUnit.factorFromKmh).toInt().coerceAtLeast(120)
    val speedFraction = (displaySpeed.toFloat() / maxScaleDisplayed.toFloat()).coerceIn(0f, 1f)

    val animatedFraction by animateFloatAsState(
        targetValue = speedFraction,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "speedometer_needle"
    )

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .testTag("speedometer_cluster_card"),
        shape = RoundedCornerShape(18.dp),
        color = colors.surfacePanel,
        border = BorderStroke(1.dp, colors.borderSubtle)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top micro telemetry bar inside instrument cluster
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(colors.surfaceElevated)
                        .border(1.dp, colors.borderSubtle, RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Explore,
                        contentDescription = null,
                        tint = colors.amberPrimary,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = gps.compassCardinal(),
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.tungstenText
                    )
                    gps.altitudeMeters?.let { alt ->
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "${alt.toInt()}m",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.secondaryText
                        )
                    }
                }

                // GPS status badge (clickable to request permission if missing)
                val gpsStatusColor = when {
                    !gps.hasPermission -> colors.amberGlow
                    gps.hasFix -> colors.gpsOk
                    else -> colors.amberMuted
                }
                val gpsStatusText = when {
                    !gps.hasPermission -> stringResource(R.string.gps_no_permission)
                    !gps.isGpsProviderEnabled -> stringResource(R.string.gps_disabled)
                    gps.hasFix -> stringResource(R.string.gps_locked)
                    else -> stringResource(R.string.gps_searching)
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(colors.surfaceElevated)
                        .border(1.dp, gpsStatusColor.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                        .clickable(enabled = !gps.hasPermission) { onRequestLocationPermission() }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                        .testTag("gps_status_pill")
                ) {
                    Icon(
                        imageVector = if (gps.hasFix) Icons.Rounded.GpsFixed else Icons.Rounded.GpsNotFixed,
                        contentDescription = stringResource(R.string.cd_gps_status),
                        tint = gpsStatusColor,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = gpsStatusText,
                        style = MaterialTheme.typography.labelSmall,
                        color = gpsStatusColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Analog + Digital BMW Amber Circular Gauge
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                val dialSize = min(maxWidth.value, maxHeight.value).dp.coerceAtLeast(140.dp)
                val isCompactDial = dialSize < 210.dp

                Box(
                    modifier = Modifier
                        .size(dialSize)
                        .aspectRatio(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val diameter = min(size.width, size.height)
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val outerRadius = diameter * 0.48f
                        val startAngle = 135f
                        val sweepTotal = 270f

                        // Matte anthracite BMW X3 F25 dial face with subtle inner glow
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    colors.surfaceElevated,
                                    colors.surfacePanel,
                                    colors.background
                                ),
                                center = center,
                                radius = outerRadius
                            ),
                            radius = outerRadius,
                            center = center
                        )

                        // Authentic BMW X3 F25 brushed satin-silver outer gauge bezel ring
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
                            radius = outerRadius,
                            center = center,
                            style = Stroke(width = diameter * 0.032f)
                        )
                        // Subtle inner chrome bevel hairline
                        drawCircle(
                            color = colors.bezelSilverLight.copy(alpha = 0.35f),
                            radius = outerRadius - diameter * 0.018f,
                            center = center,
                            style = Stroke(width = diameter * 0.005f)
                        )

                        // Inner track arc
                        val arcRadius = outerRadius * 0.83f
                        val arcTopLeft = Offset(center.x - arcRadius, center.y - arcRadius)
                        val arcSize = Size(arcRadius * 2f, arcRadius * 2f)

                        drawArc(
                            color = colors.gaugeTrack,
                            startAngle = startAngle,
                            sweepAngle = sweepTotal,
                            useCenter = false,
                            topLeft = arcTopLeft,
                            size = arcSize,
                            style = Stroke(width = diameter * 0.040f, cap = StrokeCap.Round)
                        )

                        // High-speed redline sector (top 20% of 0-260 F25 dial)
                        val redlineStart = startAngle + sweepTotal * 0.80f
                        val redlineSweep = sweepTotal * 0.20f
                        drawArc(
                            color = colors.redline.copy(alpha = if (driveMode == DriveMode.SPORT) 0.75f else 0.42f),
                            startAngle = redlineStart,
                            sweepAngle = redlineSweep,
                            useCenter = false,
                            topLeft = arcTopLeft,
                            size = arcSize,
                            style = Stroke(width = diameter * 0.020f, cap = StrokeCap.Butt)
                        )

                        // Active luminous BMW F25 red-orange sweep arc
                        val activeSweep = (sweepTotal * animatedFraction).coerceAtLeast(2f)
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
                            sweepAngle = activeSweep,
                            useCenter = false,
                            topLeft = arcTopLeft,
                            size = arcSize,
                            style = Stroke(width = diameter * 0.044f, cap = StrokeCap.Round)
                        )

                        // Crisp F25 red-orange radial graduations (52 ticks matching 0-260 every 5 km/h)
                        val totalTicks = 52
                        for (i in 0..totalTicks) {
                            val t = i.toFloat() / totalTicks.toFloat()
                            val angleDeg = startAngle + sweepTotal * t
                            val angleRad = (angleDeg * PI / 180.0)
                            val isMajor = i % 4 == 0
                            val isMedium = i % 2 == 0
                            val isRedZone = t >= 0.80f
                            val isActive = t <= animatedFraction + 0.005f

                            val tickOuter = outerRadius * 0.91f
                            val tickInner = outerRadius * when {
                                isMajor -> 0.78f
                                isMedium -> 0.83f
                                else -> 0.86f
                            }

                            val startPt = Offset(
                                x = center.x + (tickInner * cos(angleRad)).toFloat(),
                                y = center.y + (tickInner * sin(angleRad)).toFloat()
                            )
                            val endPt = Offset(
                                x = center.x + (tickOuter * cos(angleRad)).toFloat(),
                                y = center.y + (tickOuter * sin(angleRad)).toFloat()
                            )

                            val tickColor = when {
                                isRedZone && isActive -> colors.redline
                                isRedZone -> colors.redline.copy(alpha = 0.65f)
                                isActive -> colors.amberGlow
                                isMajor -> colors.amberPrimary
                                else -> colors.amberPrimary.copy(alpha = 0.58f)
                            }

                            drawLine(
                                color = tickColor,
                                start = startPt,
                                end = endPt,
                                strokeWidth = when {
                                    isMajor -> diameter * 0.014f
                                    isMedium -> diameter * 0.008f
                                    else -> diameter * 0.005f
                                },
                                cap = StrokeCap.Round
                            )
                        }

                        // Glowing BMW X3 F25 vermilion-orange needle with bright core
                        val needleAngleRad = ((startAngle + sweepTotal * animatedFraction) * PI / 180.0)
                        val needleTipRadius = outerRadius * 0.76f
                        val needleStartRadius = outerRadius * 0.42f
                        val tip = Offset(
                            x = center.x + (needleTipRadius * cos(needleAngleRad)).toFloat(),
                            y = center.y + (needleTipRadius * sin(needleAngleRad)).toFloat()
                        )
                        val tail = Offset(
                            x = center.x + (needleStartRadius * cos(needleAngleRad)).toFloat(),
                            y = center.y + (needleStartRadius * sin(needleAngleRad)).toFloat()
                        )
                        // Red-orange ambient halo
                        drawLine(
                            color = colors.amberPrimary.copy(alpha = 0.55f),
                            start = tail,
                            end = tip,
                            strokeWidth = diameter * 0.042f,
                            cap = StrokeCap.Round
                        )
                        // High-luminance glowing needle core
                        drawLine(
                            color = colors.amberGlow,
                            start = tail,
                            end = tip,
                            strokeWidth = diameter * 0.016f,
                            cap = StrokeCap.Round
                        )
                        // Hot white-orange razor center filament (signature F25 illuminated needle)
                        drawLine(
                            color = colors.tungstenText.copy(alpha = 0.85f),
                            start = tail,
                            end = tip,
                            strokeWidth = diameter * 0.005f,
                            cap = StrokeCap.Round
                        )
                    }

                    // Center high-contrast digital readout
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = displaySpeed.toString(),
                            fontFamily = ChakraPetchFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = if (isCompactDial) 46.sp else 64.sp,
                            lineHeight = if (isCompactDial) 48.sp else 66.sp,
                            color = colors.tungstenText,
                            modifier = Modifier.testTag("speedometer_value_text")
                        )
                        Text(
                            text = stringResource(
                                if (speedUnit == SpeedUnit.KMH) R.string.unit_kmh else R.string.unit_mph
                            ),
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.amberPrimary
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "0 – $maxScaleDisplayed",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.secondaryText.copy(alpha = 0.75f)
                        )
                    }
                }
            }

            // BMW OBC (On-Board Computer) Trip Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.surfaceElevated)
                    .border(1.dp, colors.borderSubtle, RoundedCornerShape(12.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                ObcMetricItem(
                    label = stringResource(R.string.trip_distance),
                    value = String.format(
                        Locale.US,
                        "%.1f %s",
                        gps.displayTripDistance(speedUnit),
                        if (speedUnit == SpeedUnit.KMH) "km" else "mi"
                    ),
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(26.dp)
                        .background(colors.borderSubtle)
                )
                ObcMetricItem(
                    label = stringResource(R.string.trip_max_speed),
                    value = "${gps.displayMaxSpeed(speedUnit)}",
                    modifier = Modifier.weight(0.75f)
                )
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(26.dp)
                        .background(colors.borderSubtle)
                )
                ObcMetricItem(
                    label = stringResource(R.string.trip_duration),
                    value = formatTripDuration(tripDurationSeconds),
                    modifier = Modifier.weight(0.95f)
                )
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(colors.amberMuted.copy(alpha = 0.35f))
                        .border(1.dp, colors.amberPrimary.copy(alpha = 0.5f), CircleShape)
                        .clickable { onResetTrip() }
                        .testTag("trip_reset_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = stringResource(R.string.cd_reset_trip),
                        tint = colors.amberGlow,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ObcMetricItem(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    val colors = LocalCockpitColors.current
    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = colors.secondaryText,
            maxLines = 1
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge,
            fontFamily = ChakraPetchFamily,
            color = colors.tungstenText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private fun formatTripDuration(totalSeconds: Long): String {
    val hours = totalSeconds / 3600L
    val minutes = (totalSeconds % 3600L) / 60L
    val seconds = totalSeconds % 60L
    return if (hours > 0L) {
        String.format(Locale.US, "%d:%02d", hours, minutes)
    } else {
        String.format(Locale.US, "%02d:%02d", minutes, seconds)
    }
}
