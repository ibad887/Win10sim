package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppType
import com.example.model.DesktopIcon
import com.example.viewmodel.WindowsDesktopViewModel
import kotlin.math.roundToInt

@Composable
fun DesktopIconView(
    viewModel: WindowsDesktopViewModel,
    desktopIcons: List<DesktopIcon>,
    selectedIconId: String?,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    var isRefreshing by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = {
                        viewModel.selectDesktopIcon(null)
                        viewModel.closeFlyouts()
                    },
                    onLongPress = { offset ->
                        viewModel.openDesktopContextMenu(offset.x, offset.y)
                    }
                )
            }
    ) {
        // Desktop Icons Vertical Flow Layout
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 74.dp),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .widthIn(max = 380.dp)
                .fillMaxHeight()
                .padding(bottom = 50.dp)
        ) {
            items(desktopIcons) { iconItem ->
                val isSelected = iconItem.id == selectedIconId

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .width(74.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(
                            if (isSelected) Color(0xFF0078D7).copy(alpha = 0.35f) else Color.Transparent
                        )
                        .border(
                            1.dp,
                            if (isSelected) Color(0xFF0078D7).copy(alpha = 0.8f) else Color.Transparent,
                            RoundedCornerShape(4.dp)
                        )
                        .pointerInput(iconItem.id) {
                            detectTapGestures(
                                onTap = { viewModel.selectDesktopIcon(iconItem.id) },
                                onDoubleTap = {
                                    viewModel.openApp(iconItem.appType, iconItem.customPayload)
                                },
                                onLongPress = { offset ->
                                    viewModel.openDesktopContextMenu(offset.x, offset.y)
                                }
                            )
                        }
                        .padding(vertical = 6.dp, horizontal = 4.dp)
                        .testTag("desktop_icon_${iconItem.id}")
                ) {
                    // Professional Polish App Tile Icon Container
                    val tileBgColor = when (iconItem.appType) {
                        AppType.FILE_EXPLORER -> Color(0xFF42A5F5)
                        AppType.EDGE_BROWSER -> Color(0xFF0078D7)
                        AppType.SETTINGS -> Color(0xFF78909C)
                        AppType.PAINT -> Color(0xFFFF7043)
                        AppType.CALCULATOR -> Color(0xFF26A69A)
                        AppType.NOTEPAD -> Color(0xFF5C6BC0)
                        AppType.TASK_MANAGER -> Color(0xFF00897B)
                        AppType.COMMAND_PROMPT -> Color(0xFF37474F)
                        AppType.MINESWEEPER -> Color(0xFFEF5350)
                        AppType.PHOTOS -> Color(0xFFAB47BC)
                        AppType.MEDIA_PLAYER -> Color(0xFFFFA726)
                    }

                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .shadow(3.dp, RoundedCornerShape(4.dp))
                            .clip(RoundedCornerShape(4.dp))
                            .background(tileBgColor)
                            .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(4.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        AppIconVisual(appType = iconItem.appType, size = 26.dp, tintOverride = Color.White)
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = iconItem.title,
                        color = Color.White,
                        fontSize = 10.5.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        lineHeight = 12.sp,
                        modifier = Modifier.shadow(2.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun DesktopContextMenu(
    position: Pair<Float, Float>?,
    viewModel: WindowsDesktopViewModel,
    modifier: Modifier = Modifier
) {
    if (position == null) return

    val (x, y) = position

    Surface(
        color = Color(0xFF242430).copy(alpha = 0.98f),
        shape = RoundedCornerShape(4.dp),
        tonalElevation = 8.dp,
        shadowElevation = 12.dp,
        modifier = modifier
            .offset { IntOffset(x.roundToInt().coerceAtMost(700), y.roundToInt().coerceAtMost(1200)) }
            .width(180.dp)
            .border(1.dp, Color(0xFF3E3E50), RoundedCornerShape(4.dp))
            .testTag("desktop_context_menu")
    ) {
        Column(modifier = Modifier.padding(vertical = 4.dp)) {
            ContextMenuItem(title = "View", icon = Icons.Default.ViewModule) {}
            ContextMenuItem(title = "Sort by", icon = Icons.Default.Sort) {}
            ContextMenuItem(title = "Refresh", icon = Icons.Default.Refresh) {
                viewModel.closeDesktopContextMenu()
            }

            Divider(color = Color(0xFF383848), modifier = Modifier.padding(vertical = 4.dp))

            ContextMenuItem(title = "New Folder", icon = Icons.Default.CreateNewFolder) {
                viewModel.createFolder("C:/Users/Administrator/Desktop", "New Folder")
                viewModel.closeDesktopContextMenu()
            }
            ContextMenuItem(title = "New Text Document", icon = Icons.Default.NoteAdd) {
                viewModel.saveTextFile("C:/Users/Administrator/Desktop", "New Text Document.txt", "")
                viewModel.closeDesktopContextMenu()
            }

            Divider(color = Color(0xFF383848), modifier = Modifier.padding(vertical = 4.dp))

            ContextMenuItem(title = "Display settings", icon = Icons.Default.DisplaySettings) {
                viewModel.openApp(AppType.SETTINGS)
            }
            ContextMenuItem(title = "Personalize", icon = Icons.Default.Brush) {
                viewModel.openApp(AppType.SETTINGS)
            }
        }
    }
}

@Composable
private fun ContextMenuItem(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = Color.LightGray, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(10.dp))
        Text(title, color = Color.White, fontSize = 11.5.sp)
    }
}
