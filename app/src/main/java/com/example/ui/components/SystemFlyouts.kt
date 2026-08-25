package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viewmodel.WindowsDesktopViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun CalendarFlyout(
    isOpen: Boolean,
    currentTime: String,
    currentDate: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = isOpen,
        enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
        modifier = modifier
    ) {
        Surface(
            color = Color(0xFF181824).copy(alpha = 0.98f),
            shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp),
            tonalElevation = 12.dp,
            shadowElevation = 16.dp,
            modifier = Modifier
                .width(280.dp)
                .padding(bottom = 46.dp)
                .testTag("calendar_flyout")
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                // Digital Clock Display
                Text(
                    text = currentTime.ifEmpty { "10:30 AM" },
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Light
                )
                Text(
                    text = currentDate.ifEmpty { "Friday, August 21, 2026" },
                    color = Color(0xFF90CAF9),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )

                Divider(color = Color(0xFF2C2C3A), modifier = Modifier.padding(vertical = 10.dp))

                // Month header
                val monthName = "August 2026"
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(monthName, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Row {
                        Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Prev", tint = Color.LightGray, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Next", tint = Color.LightGray, modifier = Modifier.size(20.dp))
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Day headers
                val daysOfWeek = listOf("Su", "Mo", "Tu", "We", "Th", "Fr", "Sa")
                Row(modifier = Modifier.fillMaxWidth()) {
                    daysOfWeek.forEach { day ->
                        Text(
                            text = day,
                            color = Color.Gray,
                            fontSize = 10.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Calendar dates (August 2026 starts on Saturday, day 1)
                // We'll show days 1..31
                val calendarDays = (1..31).toList()
                // Empty padding for start day (August 1, 2026 is Saturday -> 6 empty spaces)
                val emptySlots = 6
                val totalSlots = emptySlots + calendarDays.size

                LazyVerticalGrid(
                    columns = GridCells.Fixed(7),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    items(totalSlots) { index ->
                        if (index < emptySlots) {
                            Box(modifier = Modifier.size(24.dp))
                        } else {
                            val dayNumber = index - emptySlots + 1
                            val isToday = dayNumber == 21
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(if (isToday) accentColor else Color.Transparent),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$dayNumber",
                                    color = if (isToday) Color.White else Color.LightGray,
                                    fontSize = 10.sp,
                                    fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal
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
fun VolumeFlyout(
    isOpen: Boolean,
    masterVolume: Int,
    accentColor: Color,
    onVolumeChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = isOpen,
        enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
        modifier = modifier
    ) {
        Surface(
            color = Color(0xFF181824).copy(alpha = 0.98f),
            shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp),
            tonalElevation = 12.dp,
            shadowElevation = 16.dp,
            modifier = Modifier
                .width(260.dp)
                .padding(bottom = 46.dp)
                .testTag("volume_flyout")
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "Speakers (Realtek High Definition Audio)",
                    color = Color.LightGray,
                    fontSize = 10.sp,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        if (masterVolume > 0) Icons.Default.VolumeUp else Icons.Default.VolumeMute,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Slider(
                        value = masterVolume.toFloat(),
                        onValueChange = { onVolumeChange(it.toInt()) },
                        valueRange = 0f..100f,
                        colors = SliderDefaults.colors(
                            thumbColor = accentColor,
                            activeTrackColor = accentColor
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "$masterVolume%",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.width(32.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun NetworkFlyout(
    isOpen: Boolean,
    wifiEnabled: Boolean,
    accentColor: Color,
    onToggleWifi: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = isOpen,
        enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
        modifier = modifier
    ) {
        Surface(
            color = Color(0xFF181824).copy(alpha = 0.98f),
            shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp),
            tonalElevation = 12.dp,
            shadowElevation = 16.dp,
            modifier = Modifier
                .width(260.dp)
                .padding(bottom = 46.dp)
                .testTag("network_flyout")
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "Network & Internet",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(8.dp))

                if (wifiEnabled) {
                    // Connected Wi-Fi Card
                    Surface(
                        color = Color(0xFF222230),
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Wifi, contentDescription = null, tint = accentColor, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text("Wi-Fi 5G_Ultra_Fast", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Text("Connected, secured", color = Color.Gray, fontSize = 9.sp)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Surface(
                        color = Color(0xFF1E1E28),
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.WifiLock, contentDescription = null, tint = Color.LightGray, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text("Guest_Network", color = Color.White, fontSize = 10.sp)
                                Text("Secured", color = Color.Gray, fontSize = 8.5.sp)
                            }
                        }
                    }
                } else {
                    Text("Wi-Fi is turned off", color = Color.Gray, fontSize = 11.sp, modifier = Modifier.padding(vertical = 8.dp))
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Wi-Fi toggle button
                Button(
                    onClick = onToggleWifi,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (wifiEnabled) accentColor else Color(0xFF2C2C3A),
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier.fillMaxWidth().height(36.dp)
                ) {
                    Icon(Icons.Default.Wifi, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (wifiEnabled) "Wi-Fi: ON" else "Wi-Fi: OFF", fontSize = 11.sp)
                }
            }
        }
    }
}
