package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppType
import com.example.viewmodel.WindowsDesktopViewModel

@Composable
fun StartMenu(
    isOpen: Boolean,
    viewModel: WindowsDesktopViewModel,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var showPowerMenu by remember { mutableStateOf(false) }

    AnimatedVisibility(
        visible = isOpen,
        enter = slideInVertically(initialOffsetY = { it / 2 }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { it / 2 }) + fadeOut(),
        modifier = modifier
    ) {
        Surface(
            color = Color(0xFF181820).copy(alpha = 0.98f),
            shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp),
            tonalElevation = 12.dp,
            shadowElevation = 16.dp,
            modifier = Modifier
                .width(360.dp)
                .height(420.dp)
                .testTag("windows_start_menu")
        ) {
            Row(modifier = Modifier.fillMaxSize()) {
                // 1. Left Narrow Strip (User, Docs, Pictures, Settings, Power)
                Column(
                    modifier = Modifier
                        .width(44.dp)
                        .fillMaxHeight()
                        .background(Color(0xFF101014)),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(top = 10.dp)
                    ) {
                        IconButton(onClick = {}, modifier = Modifier.size(36.dp)) {
                            Icon(Icons.Default.Menu, contentDescription = "Menu", tint = Color.LightGray)
                        }
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(bottom = 10.dp)
                    ) {
                        // User Avatar
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(accentColor),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("A", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Documents shortcut
                        IconButton(
                            onClick = {
                                viewModel.openApp(AppType.FILE_EXPLORER, "C:/Users/Administrator/Documents")
                            },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(Icons.Default.Description, contentDescription = "Documents", tint = Color.LightGray)
                        }

                        // Pictures shortcut
                        IconButton(
                            onClick = {
                                viewModel.openApp(AppType.PHOTOS)
                            },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(Icons.Default.PhotoLibrary, contentDescription = "Pictures", tint = Color.LightGray)
                        }

                        // Settings shortcut
                        IconButton(
                            onClick = { viewModel.openApp(AppType.SETTINGS) },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(Icons.Default.Settings, contentDescription = "Settings", tint = Color.LightGray)
                        }

                        // Power Button
                        Box {
                            IconButton(
                                onClick = { showPowerMenu = !showPowerMenu },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(Icons.Default.PowerSettingsNew, contentDescription = "Power", tint = Color.LightGray)
                            }

                            DropdownMenu(
                                expanded = showPowerMenu,
                                onDismissRequest = { showPowerMenu = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Sleep") },
                                    leadingIcon = { Icon(Icons.Default.Bedtime, null) },
                                    onClick = {
                                        showPowerMenu = false
                                        viewModel.closeFlyouts()
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Shut down") },
                                    leadingIcon = { Icon(Icons.Default.PowerSettingsNew, null) },
                                    onClick = {
                                        showPowerMenu = false
                                        viewModel.showDesktop()
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Restart") },
                                    leadingIcon = { Icon(Icons.Default.RestartAlt, null) },
                                    onClick = {
                                        showPowerMenu = false
                                        viewModel.showDesktop()
                                    }
                                )
                            }
                        }
                    }
                }

                // 2. Middle Column: All Apps List with Search
                Column(
                    modifier = Modifier
                        .weight(1.1f)
                        .fillMaxHeight()
                        .padding(horizontal = 8.dp, vertical = 8.dp)
                ) {
                    // Search bar
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search apps...", fontSize = 11.sp, color = Color.Gray) },
                        leadingIcon = {
                            Icon(Icons.Default.Search, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(16.dp))
                        },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = accentColor,
                            unfocusedBorderColor = Color(0xFF333340),
                            focusedContainerColor = Color(0xFF20202A),
                            unfocusedContainerColor = Color(0xFF20202A),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .testTag("start_search_input")
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    val filteredApps = AppType.entries.filter {
                        it.title.contains(searchQuery, ignoreCase = true)
                    }

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        items(filteredApps) { appType ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(4.dp))
                                    .clickable {
                                        viewModel.openApp(appType)
                                    }
                                    .padding(horizontal = 6.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AppIconVisual(appType = appType, size = 20.dp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = appType.title,
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                // 3. Right Column: Windows 10 Live Tiles
                Column(
                    modifier = Modifier
                        .weight(1.3f)
                        .fillMaxHeight()
                        .background(Color(0xFF14141C))
                        .padding(8.dp)
                ) {
                    Text(
                        text = "Life at a glance",
                        color = Color.LightGray,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )

                    // 2x2 Grid of Live Tiles
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        // Top Row Tiles: Edge (2x1) & Weather (2x1)
                        Row(
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            LiveTile(
                                title = "Edge",
                                subtitle = "Explore Web",
                                icon = Icons.Default.Public,
                                color = Color(0xFF0078D7),
                                modifier = Modifier.weight(1f).fillMaxHeight()
                            ) {
                                viewModel.openApp(AppType.EDGE_BROWSER)
                            }

                            LiveTile(
                                title = "Weather",
                                subtitle = "72° Sunny",
                                icon = Icons.Default.WbSunny,
                                color = Color(0xFF008272),
                                modifier = Modifier.weight(1f).fillMaxHeight()
                            ) {
                                viewModel.openApp(AppType.EDGE_BROWSER)
                            }
                        }

                        // Middle Row Tiles: Photos & Paint
                        Row(
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            LiveTile(
                                title = "Photos",
                                subtitle = "Gallery",
                                icon = Icons.Default.PhotoLibrary,
                                color = Color(0xFFB146C2),
                                modifier = Modifier.weight(1f).fillMaxHeight()
                            ) {
                                viewModel.openApp(AppType.PHOTOS)
                            }

                            LiveTile(
                                title = "Paint",
                                subtitle = "Draw & Art",
                                icon = Icons.Default.Palette,
                                color = Color(0xFFD83B01),
                                modifier = Modifier.weight(1f).fillMaxHeight()
                            ) {
                                viewModel.openApp(AppType.PAINT)
                            }
                        }

                        // Bottom Row Tiles: Calculator & Minesweeper
                        Row(
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            LiveTile(
                                title = "Calculator",
                                subtitle = "Standard",
                                icon = Icons.Default.Calculate,
                                color = Color(0xFF107C41),
                                modifier = Modifier.weight(1f).fillMaxHeight()
                            ) {
                                viewModel.openApp(AppType.CALCULATOR)
                            }

                            LiveTile(
                                title = "Minesweeper",
                                subtitle = "Retro Classic",
                                icon = Icons.Default.Flag,
                                color = Color(0xFFE81123),
                                modifier = Modifier.weight(1f).fillMaxHeight()
                            ) {
                                viewModel.openApp(AppType.MINESWEEPER)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LiveTile(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        color = color,
        shape = RoundedCornerShape(2.dp),
        modifier = modifier
            .clickable { onClick() }
            .testTag("live_tile_$title")
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.85f),
                modifier = Modifier
                    .size(22.dp)
                    .align(Alignment.Center)
            )

            Column(
                modifier = Modifier.align(Alignment.BottomStart)
            ) {
                Text(
                    text = title,
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                Text(
                    text = subtitle,
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 8.sp,
                    maxLines = 1
                )
            }
        }
    }
}
