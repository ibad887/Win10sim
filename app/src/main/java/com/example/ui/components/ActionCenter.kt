package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppType
import com.example.model.SystemNotification
import com.example.viewmodel.WindowsDesktopViewModel

@Composable
fun ActionCenter(
    isOpen: Boolean,
    viewModel: WindowsDesktopViewModel,
    notifications: List<SystemNotification>,
    wifiEnabled: Boolean,
    bluetoothEnabled: Boolean,
    isDarkMode: Boolean,
    nightLight: Boolean,
    brightness: Int,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = isOpen,
        enter = slideInHorizontally(initialOffsetX = { it }) + fadeIn(),
        exit = slideOutHorizontally(targetOffsetX = { it }) + fadeOut(),
        modifier = modifier
    ) {
        Surface(
            color = Color(0xFF14141C).copy(alpha = 0.98f),
            shape = RoundedCornerShape(topStart = 8.dp),
            tonalElevation = 12.dp,
            shadowElevation = 16.dp,
            modifier = Modifier
                .width(310.dp)
                .fillMaxHeight()
                .padding(bottom = 46.dp)
                .testTag("windows_action_center")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Notifications",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (notifications.isNotEmpty()) {
                        TextButton(
                            onClick = { viewModel.clearNotifications() },
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text("Clear all", color = Color(0xFF90CAF9), fontSize = 11.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Notifications List
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    if (notifications.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("No new notifications", color = Color.Gray, fontSize = 12.sp)
                        }
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(notifications) { notif ->
                                Surface(
                                    color = Color(0xFF22222E),
                                    shape = RoundedCornerShape(4.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = notif.title,
                                                color = Color.White,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = notif.time,
                                                color = Color.Gray,
                                                fontSize = 9.sp
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(3.dp))
                                        Text(
                                            text = notif.message,
                                            color = Color.LightGray,
                                            fontSize = 10.sp,
                                            lineHeight = 13.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Divider(color = Color(0xFF2C2C3A), modifier = Modifier.padding(vertical = 10.dp))

                // Brightness Slider
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Brightness6, contentDescription = null, tint = Color.LightGray, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Slider(
                        value = brightness.toFloat(),
                        onValueChange = { viewModel.setBrightness(it.toInt()) },
                        valueRange = 10f..100f,
                        colors = SliderDefaults.colors(
                            thumbColor = accentColor,
                            activeTrackColor = accentColor
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Quick Action Grid (4 columns x 2 rows)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        QuickActionTile(
                            title = "Trackpad",
                            icon = Icons.Default.Mouse,
                            isActive = true,
                            accentColor = accentColor,
                            modifier = Modifier.weight(1f)
                        ) { viewModel.toggleVirtualTrackpad() }

                        QuickActionTile(
                            title = "Wi-Fi",
                            icon = Icons.Default.Wifi,
                            isActive = wifiEnabled,
                            accentColor = accentColor,
                            modifier = Modifier.weight(1f)
                        ) { viewModel.toggleWifi() }

                        QuickActionTile(
                            title = "Bluetooth",
                            icon = Icons.Default.Bluetooth,
                            isActive = bluetoothEnabled,
                            accentColor = accentColor,
                            modifier = Modifier.weight(1f)
                        ) { viewModel.toggleBluetooth() }

                        QuickActionTile(
                            title = "Night light",
                            icon = Icons.Default.Nightlight,
                            isActive = nightLight,
                            accentColor = accentColor,
                            modifier = Modifier.weight(1f)
                        ) { viewModel.toggleNightLight() }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        QuickActionTile(
                            title = "Dark theme",
                            icon = Icons.Default.DarkMode,
                            isActive = isDarkMode,
                            accentColor = accentColor,
                            modifier = Modifier.weight(1f)
                        ) { viewModel.toggleDarkMode() }

                        QuickActionTile(
                            title = "Battery",
                            icon = Icons.Default.BatteryChargingFull,
                            isActive = false,
                            accentColor = accentColor,
                            modifier = Modifier.weight(1f)
                        ) {}

                        QuickActionTile(
                            title = "Project",
                            icon = Icons.Default.Tv,
                            isActive = false,
                            accentColor = accentColor,
                            modifier = Modifier.weight(1f)
                        ) {}

                        QuickActionTile(
                            title = "All settings",
                            icon = Icons.Default.Settings,
                            isActive = false,
                            accentColor = accentColor,
                            modifier = Modifier.weight(1f)
                        ) { viewModel.openApp(AppType.SETTINGS) }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickActionTile(
    title: String,
    icon: ImageVector,
    isActive: Boolean,
    accentColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        color = if (isActive) accentColor else Color(0xFF262634),
        shape = RoundedCornerShape(4.dp),
        modifier = modifier
            .height(52.dp)
            .clickable { onClick() }
            .testTag("quick_action_$title")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = if (isActive) Color.White else Color.LightGray,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = title,
                color = if (isActive) Color.White else Color.LightGray,
                fontSize = 8.5.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1
            )
        }
    }
}
