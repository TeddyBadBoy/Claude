package com.bmw.carlauncher.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CastConnected
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.Splitscreen
import androidx.compose.material3.Icon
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.bmw.carlauncher.model.InstalledApp
import com.bmw.carlauncher.theme.ChakraPetchFamily
import com.bmw.carlauncher.theme.LocalCockpitColors
import com.example.R

/**
 * Adaptive full-span BMW X3 (F25) Android Auto Receiver tile for Galaxy Tab A11.
 * Auto-detects Headunit Reloaded (HUR), Carlinkit AutoKit, ZLink, or CarbitLink,
 * lets the driver toggle 50/50 split-screen vs fullscreen launch, and launches
 * or redirects to Google Play for HUR installation in 1 tap.
 */
@Composable
fun AndroidAutoGridTile(
    receiverApp: InstalledApp?,
    launchFullscreen: Boolean,
    onToggleFullscreen: (Boolean) -> Unit,
    onLaunchAndroidAuto: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCockpitColors.current
    val isReady = receiverApp != null

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("tile_android_auto"),
        shape = RoundedCornerShape(20.dp),
        color = colors.surfacePanel,
        border = BorderStroke(
            width = 1.5.dp,
            color = if (isReady) colors.amberPrimary else colors.borderSubtle
        )
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            colors.amberPrimary.copy(alpha = if (isReady) 0.16f else 0.08f),
                            Color.Transparent,
                            colors.amberPrimary.copy(alpha = 0.06f)
                        )
                    )
                )
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            val isCompact = maxWidth < 540.dp

            if (!isCompact) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AndroidAutoHeaderInfo(
                        receiverApp = receiverApp,
                        isReady = isReady,
                        modifier = Modifier.weight(1f)
                    )
                    AndroidAutoModeToggle(
                        launchFullscreen = launchFullscreen,
                        onToggleFullscreen = onToggleFullscreen
                    )
                    AndroidAutoActionButton(
                        isReady = isReady,
                        onLaunchAndroidAuto = onLaunchAndroidAuto
                    )
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AndroidAutoHeaderInfo(
                        receiverApp = receiverApp,
                        isReady = isReady,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AndroidAutoModeToggle(
                            launchFullscreen = launchFullscreen,
                            onToggleFullscreen = onToggleFullscreen,
                            modifier = Modifier.weight(1f)
                        )
                        AndroidAutoActionButton(
                            isReady = isReady,
                            onLaunchAndroidAuto = onLaunchAndroidAuto,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AndroidAutoHeaderInfo(
    receiverApp: InstalledApp?,
    isReady: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = LocalCockpitColors.current
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(colors.amberPrimary.copy(alpha = 0.20f))
                .border(
                    1.5.dp,
                    if (isReady) colors.amberPrimary else colors.borderSubtle,
                    RoundedCornerShape(13.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            if (receiverApp?.icon != null) {
                Image(
                    bitmap = receiverApp.icon,
                    contentDescription = receiverApp.label,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(8.dp))
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.CastConnected,
                    contentDescription = stringResource(R.string.tile_android_auto),
                    tint = colors.amberGlow,
                    modifier = Modifier.size(25.dp)
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = stringResource(R.string.tile_android_auto),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.tungstenText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(colors.surfaceElevated)
                        .border(
                            1.dp,
                            if (isReady) colors.gpsOk.copy(alpha = 0.65f) else colors.borderSubtle,
                            RoundedCornerShape(6.dp)
                        )
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(if (isReady) colors.gpsOk else colors.amberMuted)
                    )
                    Text(
                        text = if (isReady) stringResource(R.string.status_ready)
                        else stringResource(R.string.aa_status_not_installed),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isReady) colors.gpsOk else colors.secondaryText,
                        maxLines = 1
                    )
                }
            }

            Spacer(Modifier.height(2.dp))

            Text(
                text = receiverApp?.label ?: stringResource(R.string.aa_subtitle_install),
                style = MaterialTheme.typography.labelMedium,
                color = if (isReady) colors.amberGlow else colors.secondaryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun AndroidAutoModeToggle(
    launchFullscreen: Boolean,
    onToggleFullscreen: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCockpitColors.current
    Surface(
        onClick = { onToggleFullscreen(!launchFullscreen) },
        shape = RoundedCornerShape(12.dp),
        color = colors.surfaceElevated,
        border = BorderStroke(1.2.dp, colors.borderSubtle),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .height(48.dp)
            .testTag("aa_mode_toggle_button")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = if (launchFullscreen) Icons.Rounded.Fullscreen else Icons.Rounded.Splitscreen,
                contentDescription = null,
                tint = colors.amberGlow,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.size(6.dp))
            Text(
                text = stringResource(
                    if (launchFullscreen) R.string.aa_mode_fullscreen else R.string.aa_mode_split
                ),
                style = MaterialTheme.typography.labelMedium,
                fontFamily = ChakraPetchFamily,
                color = colors.tungstenText,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun AndroidAutoActionButton(
    isReady: Boolean,
    onLaunchAndroidAuto: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCockpitColors.current
    Surface(
        onClick = onLaunchAndroidAuto,
        shape = RoundedCornerShape(14.dp),
        color = colors.amberPrimary,
        border = BorderStroke(1.5.dp, colors.amberGlow),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .height(48.dp)
            .testTag("aa_launch_button")
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(
                    if (isReady) R.string.aa_action_launch else R.string.aa_action_install
                ),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0A0705),
                maxLines = 1
            )
        }
    }
}
