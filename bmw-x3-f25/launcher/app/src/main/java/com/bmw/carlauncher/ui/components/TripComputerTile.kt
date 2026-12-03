package com.bmw.carlauncher.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bmw.carlauncher.model.CockpitUiState
import com.bmw.carlauncher.model.SpeedUnit
import com.bmw.carlauncher.theme.ChakraPetchFamily
import com.bmw.carlauncher.theme.LocalCockpitColors
import com.example.R
import java.util.Locale

/**
 * Full-width BMW X3 (F25) On-Board Trip Computer Grid Tile.
 * Calculates real-time distance traveled, average moving speed, trip progress,
 * and Estimated Time to Destination (ETA) from FusedLocationProviderClient GPS telemetry,
 * with a prominent tactile Reset button for starting a new trip.
 */
@Composable
fun TripComputerGridTile(
    state: CockpitUiState,
    onResetTrip: () -> Unit,
    onAdjustTargetDistance: (Double) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCockpitColors.current
    val unitSuffix = if (state.settings.speedUnit == SpeedUnit.KMH) "km" else "mi"
    val speedUnitShort = if (state.settings.speedUnit == SpeedUnit.KMH) "km/h" else "mph"

    val traveledDisplay = state.gps.displayTripDistance(state.settings.speedUnit)
    val remainingDisplay = state.remainingDistanceDisplay()
    val targetDisplay = state.targetDistanceDisplay()
    val avgSpeedDisplay = (state.averageMovingSpeedKmh() * state.settings.speedUnit.factorFromKmh)
        .toInt()
        .coerceAtLeast(0)
    val etaMinutes = state.estimatedMinutesToDestination()
    val progressTarget = state.tripProgressFraction()

    val animatedProgress by animateFloatAsState(
        targetValue = progressTarget,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "trip_computer_progress"
    )

    Surface(
        modifier = modifier.testTag("tile_trip_computer"),
        shape = RoundedCornerShape(20.dp),
        color = colors.surfacePanel,
        border = BorderStroke(1.5.dp, colors.amberPrimary.copy(alpha = 0.65f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            colors.amberPrimary.copy(alpha = 0.08f),
                            Color.Transparent,
                            colors.amberPrimary.copy(alpha = 0.05f)
                        )
                    )
                )
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // 1. Header Row: OBC Title, Live Average Moving Speed Badge, and New Trip Reset Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(colors.amberPrimary.copy(alpha = 0.18f))
                            .border(1.dp, colors.amberPrimary.copy(alpha = 0.6f), RoundedCornerShape(9.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Route,
                            contentDescription = stringResource(R.string.tile_trip_computer),
                            tint = colors.amberGlow,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Text(
                        text = stringResource(R.string.tile_trip_computer),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.tungstenText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    // Average Moving Speed Chip
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(colors.surfaceElevated)
                            .border(1.dp, colors.borderSubtle, RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                            .testTag("trip_avg_speed_chip")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Speed,
                            contentDescription = null,
                            tint = colors.amberGlow,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "${stringResource(R.string.trip_avg_speed)} $avgSpeedDisplay $speedUnitShort",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = ChakraPetchFamily,
                            color = colors.tungstenText,
                            maxLines = 1
                        )
                    }
                }

                // Prominent Tactile Reset Button (>=48.dp touch target)
                Surface(
                    onClick = onResetTrip,
                    shape = RoundedCornerShape(12.dp),
                    color = colors.amberPrimary.copy(alpha = 0.22f),
                    border = BorderStroke(1.2.dp, colors.amberPrimary),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("trip_computer_reset_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.RestartAlt,
                            contentDescription = stringResource(R.string.cd_reset_trip),
                            tint = colors.amberGlow,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = stringResource(R.string.trip_new_trip),
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.tungstenText,
                            maxLines = 1
                        )
                    }
                }
            }

            // 2. Three Primary Telemetry Blocks: Distance Traveled | ETA | Remaining & Target Adjust
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Block A: Distance Traveled + Trip Duration
                TripMetricBox(
                    label = stringResource(R.string.trip_traveled),
                    valueText = String.format(Locale.US, "%.1f %s", traveledDisplay, unitSuffix),
                    subtitleText = "${stringResource(R.string.trip_duration)} ${formatTripClock(state.tripDurationSeconds)}",
                    valueColor = colors.tungstenText,
                    accentBorder = colors.borderSubtle,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .testTag("trip_distance_traveled_box")
                )

                // Block B: Estimated Time to Destination (ETA + Arrival Clock)
                val etaValue = formatEtaDuration(etaMinutes)
                val etaSubtitle = when {
                    etaMinutes == null -> stringResource(R.string.trip_eta_waiting)
                    etaMinutes == 0L -> stringResource(R.string.trip_eta_arrived)
                    state.etaArrivalClockText != null -> "Przyjazd • ${state.etaArrivalClockText}"
                    else -> "GPS aktywny"
                }
                val etaAccent = when {
                    etaMinutes == 0L -> colors.gpsOk
                    etaMinutes != null -> colors.amberGlow
                    else -> colors.secondaryText
                }

                TripMetricBox(
                    label = stringResource(R.string.trip_eta),
                    valueText = etaValue,
                    subtitleText = etaSubtitle,
                    valueColor = etaAccent,
                    accentBorder = if (etaMinutes != null) colors.amberPrimary.copy(alpha = 0.6f) else colors.borderSubtle,
                    leadingIcon = Icons.Rounded.Schedule,
                    modifier = Modifier
                        .weight(1.1f)
                        .fillMaxHeight()
                        .testTag("trip_eta_box")
                )

                // Block C: Remaining Distance & Tactile Target Distance Adjuster (-25 / +25 km)
                Column(
                    modifier = Modifier
                        .weight(1.15f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.surfaceElevated)
                        .border(1.dp, colors.borderSubtle, RoundedCornerShape(14.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .testTag("trip_remaining_box"),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Flag,
                                contentDescription = null,
                                tint = colors.amberGlow,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = stringResource(R.string.trip_remaining),
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.secondaryText,
                                maxLines = 1
                            )
                        }
                        Text(
                            text = String.format(Locale.US, "CEL %.0f %s", targetDisplay, unitSuffix),
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = ChakraPetchFamily,
                            color = colors.amberGlow,
                            maxLines = 1
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(colors.surfacePanel)
                                .border(1.dp, colors.borderSubtle, CircleShape)
                                .clickable { onAdjustTargetDistance(-25.0) }
                                .testTag("trip_target_minus_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Remove,
                                contentDescription = stringResource(R.string.cd_trip_target_minus),
                                tint = colors.tungstenText,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Text(
                            text = String.format(Locale.US, "%.1f %s", remainingDisplay, unitSuffix),
                            fontFamily = ChakraPetchFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = colors.tungstenText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(colors.surfacePanel)
                                .border(1.dp, colors.amberPrimary.copy(alpha = 0.7f), CircleShape)
                                .clickable { onAdjustTargetDistance(25.0) }
                                .testTag("trip_target_plus_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = stringResource(R.string.cd_trip_target_plus),
                                tint = colors.amberGlow,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // 3. Bottom Luminous BMW F25 Trip Progress Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LinearProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier
                        .weight(1f)
                        .height(6.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .testTag("trip_progress_bar"),
                    color = if (progressTarget >= 1f) colors.gpsOk else colors.amberPrimary,
                    trackColor = colors.gaugeTrack,
                    strokeCap = StrokeCap.Round
                )
                Text(
                    text = "${(progressTarget * 100f).toInt()}%",
                    style = MaterialTheme.typography.labelMedium,
                    fontFamily = ChakraPetchFamily,
                    color = if (progressTarget >= 1f) colors.gpsOk else colors.amberGlow
                )
            }
        }
    }
}

@Composable
private fun TripMetricBox(
    label: String,
    valueText: String,
    subtitleText: String,
    valueColor: Color,
    accentBorder: Color,
    modifier: Modifier = Modifier,
    leadingIcon: androidx.compose.ui.graphics.vector.ImageVector? = null
) {
    val colors = LocalCockpitColors.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(colors.surfaceElevated)
            .border(1.dp, accentBorder, RoundedCornerShape(14.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = colors.amberGlow,
                    modifier = Modifier.size(13.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = colors.secondaryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Text(
            text = valueText,
            fontFamily = ChakraPetchFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
            lineHeight = 24.sp,
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Text(
            text = subtitleText,
            style = MaterialTheme.typography.labelSmall,
            color = colors.secondaryText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

fun formatEtaDuration(minutes: Long?): String {
    if (minutes == null) return "--:--"
    if (minutes <= 0L) return "0 min"
    val hours = minutes / 60L
    val remMinutes = minutes % 60L
    return if (hours > 0L) {
        "${hours}h ${remMinutes}m"
    } else {
        "$remMinutes min"
    }
}

private fun formatTripClock(totalSeconds: Long): String {
    val safe = totalSeconds.coerceAtLeast(0L)
    val hours = safe / 3600L
    val minutes = (safe % 3600L) / 60L
    val seconds = safe % 60L
    return if (hours > 0L) {
        String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format(Locale.US, "%02d:%02d", minutes, seconds)
    }
}
