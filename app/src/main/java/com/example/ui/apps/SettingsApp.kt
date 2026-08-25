package com.example.ui.apps

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.TrackpadPosition
import com.example.viewmodel.WallpaperOption
import com.example.viewmodel.WindowsDesktopViewModel

enum class SettingsPage {
    HOME,
    PERSONALIZATION,
    POINTER_MOUSE,
    SYSTEM,
    ABOUT
}

@Composable
fun SettingsApp(
    viewModel: WindowsDesktopViewModel,
    modifier: Modifier = Modifier
) {
    var currentPage by remember { mutableStateOf(SettingsPage.HOME) }

    val wallpaper by viewModel.wallpaper.collectAsState()
    val accentColor by viewModel.accentColor.collectAsState()
    val isDarkMode by viewModel.isDarkMode.collectAsState()
    val pointerState by viewModel.pointerState.collectAsState()

    val accentColorsList = listOf(
        Color(0xFF0078D7), // Windows Blue
        Color(0xFFE81123), // Red
        Color(0xFF107C41), // Green
        Color(0xFFB146C2), // Purple
        Color(0xFFFF8C00), // Orange
        Color(0xFF008272), // Teal
        Color(0xFF0063B1), // Deep Blue
        Color(0xFF515C6B)  // Slate
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF1E1E24))
    ) {
        // Settings Top Navigation
        Surface(
            color = Color(0xFF181820),
            modifier = Modifier.fillMaxWidth().height(36.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (currentPage != SettingsPage.HOME) {
                    IconButton(
                        onClick = { currentPage = SettingsPage.HOME },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.LightGray, modifier = Modifier.size(16.dp))
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Settings", color = Color.Gray, fontSize = 11.sp, modifier = Modifier.clickable { currentPage = SettingsPage.HOME })
                    Text(" > ", color = Color.Gray, fontSize = 11.sp)
                }
                Text(
                    text = when (currentPage) {
                        SettingsPage.HOME -> "Windows Settings"
                        SettingsPage.PERSONALIZATION -> "Personalization"
                        SettingsPage.POINTER_MOUSE -> "Devices > Mouse & Pointer"
                        SettingsPage.SYSTEM -> "System"
                        SettingsPage.ABOUT -> "System > About"
                    },
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Settings Content
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            when (currentPage) {
                SettingsPage.HOME -> {
                    // Grid of 6 Main Categories
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 130.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        item {
                            SettingsCategoryCard(
                                title = "Personalization",
                                desc = "Background, colors, lock screen",
                                icon = Icons.Default.Palette
                            ) { currentPage = SettingsPage.PERSONALIZATION }
                        }
                        item {
                            SettingsCategoryCard(
                                title = "Mouse & Pointer",
                                desc = "Trackpad, sensitivity, buttons",
                                icon = Icons.Default.Mouse
                            ) { currentPage = SettingsPage.POINTER_MOUSE }
                        }
                        item {
                            SettingsCategoryCard(
                                title = "System",
                                desc = "Display, sound, notifications",
                                icon = Icons.Default.Computer
                            ) { currentPage = SettingsPage.SYSTEM }
                        }
                        item {
                            SettingsCategoryCard(
                                title = "About Windows",
                                desc = "Device specs, Windows specs",
                                icon = Icons.Default.Info
                            ) { currentPage = SettingsPage.ABOUT }
                        }
                    }
                }

                SettingsPage.PERSONALIZATION -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            Text("Background Wallpaper", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                WallpaperOption.entries.forEach { option ->
                                    val isSelected = wallpaper == option
                                    Surface(
                                        color = if (isSelected) accentColor else Color(0xFF2B2B36),
                                        shape = RoundedCornerShape(4.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable { viewModel.setWallpaper(option) }
                                            .padding(2.dp)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(6.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Icon(Icons.Default.Wallpaper, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(option.displayName, color = Color.White, fontSize = 9.sp, maxLines = 1)
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            Divider(color = Color(0xFF2C2C3A))
                        }

                        item {
                            Text("Windows Accent Color", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                accentColorsList.forEach { color ->
                                    val isSelected = accentColor == color
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(color)
                                            .border(2.dp, if (isSelected) Color.White else Color.Transparent, CircleShape)
                                            .clickable { viewModel.setAccentColor(color) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isSelected) {
                                            Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            Divider(color = Color(0xFF2C2C3A))
                        }

                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("Dark Mode Theme", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    Text("Choose your default Windows mode", color = Color.Gray, fontSize = 10.sp)
                                }
                                Switch(
                                    checked = isDarkMode,
                                    onCheckedChange = { viewModel.toggleDarkMode() },
                                    colors = SwitchDefaults.colors(checkedThumbColor = accentColor)
                                )
                            }
                        }
                    }
                }

                SettingsPage.POINTER_MOUSE -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("Virtual Trackpad Controller", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    Text("Separated pointer touchpad overlay", color = Color.Gray, fontSize = 10.sp)
                                }
                                Switch(
                                    checked = pointerState.showVirtualTrackpad,
                                    onCheckedChange = { viewModel.toggleVirtualTrackpad() },
                                    colors = SwitchDefaults.colors(checkedThumbColor = accentColor)
                                )
                            }
                        }

                        item {
                            Divider(color = Color(0xFF2C2C3A))
                        }

                        item {
                            Text("Pointer Speed & Sensitivity (${pointerState.sensitivity}x)", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Slider(
                                value = pointerState.sensitivity,
                                onValueChange = { viewModel.setPointerSensitivity(it) },
                                valueRange = 0.5f..2.5f,
                                steps = 7,
                                colors = SliderDefaults.colors(thumbColor = accentColor, activeTrackColor = accentColor)
                            )
                        }

                        item {
                            Divider(color = Color(0xFF2C2C3A))
                        }

                        item {
                            Text("Trackpad Position", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                TrackpadPosBtn("Bottom Right", pointerState.trackpadPosition == TrackpadPosition.BOTTOM_RIGHT) {
                                    viewModel.setTrackpadPosition(TrackpadPosition.BOTTOM_RIGHT)
                                }
                                TrackpadPosBtn("Bottom Left", pointerState.trackpadPosition == TrackpadPosition.BOTTOM_LEFT) {
                                    viewModel.setTrackpadPosition(TrackpadPosition.BOTTOM_LEFT)
                                }
                                TrackpadPosBtn("Center", pointerState.trackpadPosition == TrackpadPosition.BOTTOM_CENTER) {
                                    viewModel.setTrackpadPosition(TrackpadPosition.BOTTOM_CENTER)
                                }
                            }
                        }
                    }
                }

                SettingsPage.SYSTEM -> {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Display Resolution: 1080 x 1920 (Recommended)", color = Color.White, fontSize = 12.sp)
                        Text("Night Light: OFF", color = Color.White, fontSize = 12.sp)
                        Text("Audio Output: Realtek High Definition Audio", color = Color.White, fontSize = 12.sp)
                    }
                }

                SettingsPage.ABOUT -> {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Device Specifications", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text("Device name: WIN10-DESKTOP-SIM", color = Color.LightGray, fontSize = 11.sp)
                        Text("Processor: Intel(R) Core(TM) i7-10700K CPU @ 3.80GHz", color = Color.LightGray, fontSize = 11.sp)
                        Text("Installed RAM: 16.0 GB (15.8 GB usable)", color = Color.LightGray, fontSize = 11.sp)
                        Text("System type: 64-bit operating system, ARM/x64-based processor", color = Color.LightGray, fontSize = 11.sp)
                        Text("Pen and touch: Virtual Separated Trackpad Pointer support", color = Color(0xFF90CAF9), fontSize = 11.sp)

                        Divider(color = Color(0xFF2C2C3A), modifier = Modifier.padding(vertical = 4.dp))

                        Text("Windows Specifications", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text("Edition: Windows 10 Pro", color = Color.LightGray, fontSize = 11.sp)
                        Text("Version: 22H2", color = Color.LightGray, fontSize = 11.sp)
                        Text("OS build: 19045.3803", color = Color.LightGray, fontSize = 11.sp)
                        Text("Experience: Windows Feature Experience Pack 1000.19045.1000.0", color = Color.LightGray, fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsCategoryCard(
    title: String,
    desc: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Surface(
        color = Color(0xFF262632),
        shape = RoundedCornerShape(6.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(84.dp)
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = null, tint = Color(0xFF0078D7), modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.height(4.dp))
            Text(title, color = Color.White, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
            Text(desc, color = Color.Gray, fontSize = 9.sp, maxLines = 1)
        }
    }
}

@Composable
private fun TrackpadPosBtn(title: String, isSelected: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isSelected) Color(0xFF0078D7) else Color(0xFF2B2B36),
            contentColor = Color.White
        ),
        shape = RoundedCornerShape(4.dp),
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
        modifier = Modifier.height(30.dp)
    ) {
        Text(title, fontSize = 10.sp)
    }
}
