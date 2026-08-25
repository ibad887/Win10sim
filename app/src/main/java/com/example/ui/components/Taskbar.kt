package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppType
import com.example.model.WindowDisplayState
import com.example.model.WindowItem
import com.example.viewmodel.WindowsDesktopViewModel

@Composable
fun Taskbar(
    viewModel: WindowsDesktopViewModel,
    windows: List<WindowItem>,
    focusedWindowId: String?,
    currentTime: String,
    currentDate: String,
    isStartOpen: Boolean,
    isActionCenterOpen: Boolean,
    wifiEnabled: Boolean,
    masterVolume: Int,
    unreadNotificationsCount: Int,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    // Default pinned apps in taskbar
    val pinnedApps = listOf(
        AppType.EDGE_BROWSER,
        AppType.FILE_EXPLORER,
        AppType.NOTEPAD,
        AppType.CALCULATOR,
        AppType.PAINT,
        AppType.COMMAND_PROMPT
    )

    // All apps to show on taskbar (pinned + currently opened)
    val openedAppTypes = windows.map { it.appType }.distinct()
    val allTaskbarApps = (pinnedApps + openedAppTypes).distinct()

    Surface(
        color = Color(0xFF101014).copy(alpha = 0.96f),
        tonalElevation = 6.dp,
        modifier = modifier
            .fillMaxWidth()
            .height(46.dp)
            .testTag("windows_taskbar")
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 1. Windows Start Button
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(46.dp)
                    .background(if (isStartOpen) accentColor.copy(alpha = 0.6f) else Color.Transparent)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple()
                    ) { viewModel.toggleStartMenu() }
                    .testTag("start_menu_button"),
                contentAlignment = Alignment.Center
            ) {
                // Windows 10 Logo (4 small squares)
                Windows10Logo(tint = if (isStartOpen) Color.White else Color(0xFF00ADEF), size = 18.dp)
            }

            // 2. Search Box / Cortana Icon
            Surface(
                color = Color(0xFF202028),
                shape = RoundedCornerShape(2.dp),
                modifier = Modifier
                    .padding(horizontal = 4.dp)
                    .height(34.dp)
                    .width(130.dp)
                    .clickable { viewModel.toggleStartMenu() }
                    .testTag("taskbar_search_box")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 8.dp)
                ) {
                    Icon(
                        Icons.Default.Search,
                        contentDescription = "Search",
                        tint = Color.LightGray,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Type here to search",
                        color = Color.Gray,
                        fontSize = 11.sp,
                        maxLines = 1
                    )
                }
            }

            // 3. Task View Icon
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(38.dp)
                    .clickable { viewModel.toggleTaskView() }
                    .testTag("task_view_button"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.ViewCarousel,
                    contentDescription = "Task View",
                    tint = Color.LightGray,
                    modifier = Modifier.size(18.dp)
                )
            }

            // 4. Running & Pinned Apps List
            LazyRow(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalAlignment = Alignment.CenterVertically,
                contentPadding = PaddingValues(horizontal = 2.dp)
            ) {
                items(allTaskbarApps) { appType ->
                    val openInstances = windows.filter { it.appType == appType }
                    val isRunning = openInstances.isNotEmpty()
                    val isFocused = openInstances.any { it.id == focusedWindowId && it.displayState != WindowDisplayState.MINIMIZED }

                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .width(42.dp)
                            .padding(horizontal = 2.dp)
                            .background(
                                when {
                                    isFocused -> Color.White.copy(alpha = 0.15f)
                                    isRunning -> Color.White.copy(alpha = 0.08f)
                                    else -> Color.Transparent
                                }
                            )
                            .clickable {
                                if (isRunning) {
                                    val topWindow = openInstances.first()
                                    if (topWindow.displayState == WindowDisplayState.MINIMIZED) {
                                        viewModel.focusWindow(topWindow.id)
                                    } else if (isFocused) {
                                        viewModel.minimizeWindow(topWindow.id)
                                    } else {
                                        viewModel.focusWindow(topWindow.id)
                                    }
                                } else {
                                    viewModel.openApp(appType)
                                }
                            }
                            .testTag("taskbar_app_${appType.name}"),
                        contentAlignment = Alignment.Center
                    ) {
                        // App Icon
                        AppIconVisual(appType = appType, size = 22.dp)

                        // Bottom running indicator line
                        if (isRunning) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth(if (isFocused) 0.85f else 0.45f)
                                    .height(2.5.dp)
                                    .clip(RoundedCornerShape(1.dp))
                                    .background(accentColor)
                            )
                        }
                    }
                }
            }

            // 5. System Tray (Wi-Fi, Volume, Battery, Clock, Notifications)
            Row(
                modifier = Modifier
                    .fillMaxHeight()
                    .padding(end = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Wi-Fi
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .padding(horizontal = 4.dp)
                        .clickable { viewModel.toggleNetworkFlyout() }
                        .testTag("tray_wifi"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        if (wifiEnabled) Icons.Default.Wifi else Icons.Default.WifiOff,
                        contentDescription = "Wi-Fi",
                        tint = if (wifiEnabled) Color.White else Color.Gray,
                        modifier = Modifier.size(16.dp)
                    )
                }

                // Volume
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .padding(horizontal = 4.dp)
                        .clickable { viewModel.toggleVolumeFlyout() }
                        .testTag("tray_volume"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        if (masterVolume > 0) Icons.Default.VolumeUp else Icons.Default.VolumeMute,
                        contentDescription = "Volume",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }

                // Battery Status
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .padding(horizontal = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.BatteryFull,
                        contentDescription = "Battery",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }

                // Clock & Date Flyout Trigger
                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .padding(horizontal = 6.dp)
                        .clickable { viewModel.toggleCalendarFlyout() }
                        .testTag("tray_clock"),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = currentTime.ifEmpty { "10:00 AM" },
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        lineHeight = 11.sp
                    )
                    Text(
                        text = currentDate.ifEmpty { "8/21/2026" },
                        color = Color.LightGray,
                        fontSize = 9.sp,
                        lineHeight = 10.sp
                    )
                }

                // Action Center / Notifications Icon
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(36.dp)
                        .background(if (isActionCenterOpen) accentColor.copy(alpha = 0.4f) else Color.Transparent)
                        .clickable { viewModel.toggleActionCenter() }
                        .testTag("tray_action_center"),
                    contentAlignment = Alignment.Center
                ) {
                    BadgedBox(
                        badge = {
                            if (unreadNotificationsCount > 0) {
                                Badge(containerColor = accentColor) {
                                    Text("$unreadNotificationsCount", fontSize = 8.sp)
                                }
                            }
                        }
                    ) {
                        Icon(
                            Icons.Default.ChatBubbleOutline,
                            contentDescription = "Action Center",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                // Show Desktop Bar at the very right
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(6.dp)
                        .background(Color(0xFF33333E))
                        .clickable { viewModel.showDesktop() }
                        .testTag("tray_show_desktop")
                )
            }
        }
    }
}

@Composable
fun Windows10Logo(tint: Color, size: androidx.compose.ui.unit.Dp, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.size(size),
        verticalArrangement = Arrangement.spacedBy(1.5.dp)
    ) {
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(1.5.dp)
        ) {
            Box(modifier = Modifier.weight(1f).fillMaxHeight().background(tint))
            Box(modifier = Modifier.weight(1f).fillMaxHeight().background(tint))
        }
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(1.5.dp)
        ) {
            Box(modifier = Modifier.weight(1f).fillMaxHeight().background(tint))
            Box(modifier = Modifier.weight(1f).fillMaxHeight().background(tint))
        }
    }
}

@Composable
fun AppIconVisual(
    appType: AppType,
    size: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier,
    tintOverride: Color? = null
) {
    val (icon, defaultTint) = when (appType) {
        AppType.FILE_EXPLORER -> Icons.Default.Folder to Color(0xFFFFD54F)
        AppType.NOTEPAD -> Icons.Default.Description to Color(0xFF64B5F6)
        AppType.CALCULATOR -> Icons.Default.Calculate to Color(0xFF81C784)
        AppType.PAINT -> Icons.Default.Palette to Color(0xFFFF8A65)
        AppType.COMMAND_PROMPT -> Icons.Default.Terminal to Color(0xFFB0BEC5)
        AppType.EDGE_BROWSER -> Icons.Default.Public to Color(0xFF0078D7)
        AppType.TASK_MANAGER -> Icons.Default.Speed to Color(0xFF4DB6AC)
        AppType.SETTINGS -> Icons.Default.Settings to Color(0xFF90A4AE)
        AppType.MINESWEEPER -> Icons.Default.Flag to Color(0xFFE57373)
        AppType.PHOTOS -> Icons.Default.PhotoLibrary to Color(0xFFBA68C8)
        AppType.MEDIA_PLAYER -> Icons.Default.MusicNote to Color(0xFFFFB74D)
    }

    Icon(
        imageVector = icon,
        contentDescription = appType.title,
        tint = tintOverride ?: defaultTint,
        modifier = modifier.size(size)
    )
}
