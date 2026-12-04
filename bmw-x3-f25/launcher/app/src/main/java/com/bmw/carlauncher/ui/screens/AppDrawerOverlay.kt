package com.bmw.carlauncher.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.bmw.carlauncher.model.AppCategory
import com.bmw.carlauncher.model.DrawerFilter
import com.bmw.carlauncher.model.InstalledApp
import com.bmw.carlauncher.theme.LocalCockpitColors
import com.example.R

@Composable
fun AppDrawerOverlay(
    apps: List<InstalledApp>,
    pinnedPackages: List<String>,
    onLaunchApp: (String) -> Unit,
    onTogglePin: (String) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onClose() }

    val colors = LocalCockpitColors.current
    var searchQuery by remember { mutableStateOf("") }
    var activeFilter by remember { mutableStateOf(DrawerFilter.ALL) }

    val filteredApps = remember(apps, pinnedPackages, searchQuery, activeFilter) {
        apps.filter { app ->
            val matchesQuery = searchQuery.isBlank() ||
                app.label.contains(searchQuery.trim(), ignoreCase = true)
            val matchesCategory = when (activeFilter) {
                DrawerFilter.ALL -> true
                DrawerFilter.NAVIGATION -> app.category == AppCategory.NAVIGATION
                DrawerFilter.MEDIA -> app.category == AppCategory.MEDIA
                DrawerFilter.PINNED -> pinnedPackages.contains(app.packageName)
            }
            matchesQuery && matchesCategory
        }
    }

    Surface(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .testTag("app_drawer_overlay"),
        shape = RoundedCornerShape(18.dp),
        color = colors.surfacePanel,
        border = BorderStroke(1.dp, colors.borderSubtle)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp)
        ) {
            // Header with Title, Filter Chips, Search, and Close
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.drawer_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.amberPrimary
                    )
                    Text(
                        text = stringResource(R.string.badge_split_50_50),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.amberGlow
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    DrawerFilterChip(
                        label = stringResource(R.string.drawer_filter_all),
                        selected = activeFilter == DrawerFilter.ALL,
                        onClick = { activeFilter = DrawerFilter.ALL }
                    )
                    DrawerFilterChip(
                        label = stringResource(R.string.drawer_filter_nav),
                        selected = activeFilter == DrawerFilter.NAVIGATION,
                        onClick = { activeFilter = DrawerFilter.NAVIGATION }
                    )
                    DrawerFilterChip(
                        label = stringResource(R.string.drawer_filter_media),
                        selected = activeFilter == DrawerFilter.MEDIA,
                        onClick = { activeFilter = DrawerFilter.MEDIA }
                    )
                    DrawerFilterChip(
                        label = stringResource(R.string.drawer_filter_pinned),
                        selected = activeFilter == DrawerFilter.PINNED,
                        onClick = { activeFilter = DrawerFilter.PINNED }
                    )
                }

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            text = stringResource(R.string.drawer_search_hint),
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.secondaryText
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = colors.amberPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colors.amberPrimary,
                        unfocusedBorderColor = colors.borderSubtle,
                        focusedTextColor = colors.tungstenText,
                        unfocusedTextColor = colors.tungstenText,
                        cursorColor = colors.amberGlow
                    ),
                    modifier = Modifier
                        .width(220.dp)
                        .testTag("drawer_search_input")
                )

                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(colors.surfaceElevated)
                        .border(1.dp, colors.borderSubtle, CircleShape)
                        .clickable { onClose() }
                        .testTag("drawer_close_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.cd_close_overlay),
                        tint = colors.amberGlow,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            if (filteredApps.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.drawer_empty),
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.secondaryText
                    )
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 112.dp),
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredApps, key = { it.packageName }) { app ->
                        val isPinned = pinnedPackages.contains(app.packageName)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(colors.surfaceElevated)
                                .border(
                                    1.dp,
                                    if (isPinned) colors.amberPrimary else colors.borderSubtle,
                                    RoundedCornerShape(14.dp)
                                )
                                .clickable { onLaunchApp(app.packageName) }
                                .padding(10.dp)
                                .testTag("drawer_app_${app.packageName}")
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                if (app.icon != null) {
                                    Image(
                                        bitmap = app.icon,
                                        contentDescription = app.label,
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.Apps,
                                        contentDescription = app.label,
                                        tint = colors.amberPrimary,
                                        modifier = Modifier.size(44.dp)
                                    )
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = app.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.tungstenText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isPinned) colors.amberPrimary.copy(alpha = 0.28f)
                                        else colors.background.copy(alpha = 0.55f)
                                    )
                                    .clickable { onTogglePin(app.packageName) }
                                    .testTag("pin_app_${app.packageName}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PushPin,
                                    contentDescription = stringResource(R.string.cd_pin_app),
                                    tint = if (isPinned) colors.amberGlow else colors.secondaryText,
                                    modifier = Modifier.size(14.dp)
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
private fun DrawerFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val colors = LocalCockpitColors.current
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) colors.amberPrimary.copy(alpha = 0.25f) else colors.surfaceElevated)
            .border(
                1.dp,
                if (selected) colors.amberPrimary else colors.borderSubtle,
                RoundedCornerShape(10.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) colors.amberGlow else colors.secondaryText,
            maxLines = 1
        )
    }
}
