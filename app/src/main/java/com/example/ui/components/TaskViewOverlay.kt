package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DesktopWindows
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
import com.example.model.WindowItem
import com.example.viewmodel.WindowsDesktopViewModel

@Composable
fun TaskViewOverlay(
    viewModel: WindowsDesktopViewModel,
    windows: List<WindowItem>,
    modifier: Modifier = Modifier
) {
    var activeVirtualDesktop by remember { mutableStateOf(1) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF101018).copy(alpha = 0.94f))
            .clickable { viewModel.toggleTaskView() }
            .testTag("task_view_overlay")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Virtual Desktops Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Desktop 1
                Surface(
                    color = if (activeVirtualDesktop == 1) Color(0xFF0078D7) else Color(0xFF262632),
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier
                        .width(110.dp)
                        .fillMaxHeight()
                        .clickable { activeVirtualDesktop = 1 }
                ) {
                    Column(
                        modifier = Modifier.padding(6.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.DesktopWindows, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                        Text("Desktop 1", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Medium)
                    }
                }

                // Desktop 2
                Surface(
                    color = if (activeVirtualDesktop == 2) Color(0xFF0078D7) else Color(0xFF262632),
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier
                        .width(110.dp)
                        .fillMaxHeight()
                        .clickable { activeVirtualDesktop = 2 }
                ) {
                    Column(
                        modifier = Modifier.padding(6.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.DesktopWindows, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                        Text("Desktop 2", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Medium)
                    }
                }

                // New Desktop Button
                Surface(
                    color = Color(0xFF1E1E28),
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier
                        .width(90.dp)
                        .fillMaxHeight()
                        .clickable { /* Add virtual desktop */ }
                ) {
                    Column(
                        modifier = Modifier.padding(6.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = Color.LightGray, modifier = Modifier.size(20.dp))
                        Text("New desktop", color = Color.LightGray, fontSize = 9.5.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Open Windows Grid
            Text("Open Windows (${windows.size})", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))

            if (windows.isEmpty()) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text("No open windows on this desktop.", color = Color.Gray, fontSize = 12.sp)
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 150.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f).fillMaxWidth()
                ) {
                    items(windows) { win ->
                        Surface(
                            color = Color(0xFF20202C),
                            shape = RoundedCornerShape(6.dp),
                            shadowElevation = 8.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(110.dp)
                                .border(1.dp, Color(0xFF383848), RoundedCornerShape(6.dp))
                                .clickable {
                                    viewModel.focusWindow(win.id)
                                    viewModel.toggleTaskView()
                                }
                        ) {
                            Column(modifier = Modifier.fillMaxSize()) {
                                // Thumbnail header
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Color(0xFF282836))
                                        .padding(horizontal = 6.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                        AppIconVisual(appType = win.appType, size = 14.dp)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(win.title, color = Color.White, fontSize = 10.sp, maxLines = 1)
                                    }
                                    Icon(
                                        Icons.Default.Close,
                                        contentDescription = "Close",
                                        tint = Color.LightGray,
                                        modifier = Modifier
                                            .size(14.dp)
                                            .clickable { viewModel.closeWindow(win.id) }
                                    )
                                }

                                // Thumbnail preview representation
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth()
                                        .background(Color(0xFF16161E)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    AppIconVisual(appType = win.appType, size = 32.dp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
