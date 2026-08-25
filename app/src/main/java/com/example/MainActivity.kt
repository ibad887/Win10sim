package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryFull
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiOff
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.AppType
import com.example.model.VirtualFile
import com.example.ui.apps.*
import com.example.ui.components.*
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.WallpaperOption
import com.example.viewmodel.WindowsDesktopViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Windows10DesktopScreen()
                }
            }
        }
    }
}

@Composable
fun Windows10DesktopScreen(
    viewModel: WindowsDesktopViewModel = viewModel()
) {
    val windows by viewModel.windows.collectAsState()
    val focusedWindowId by viewModel.focusedWindowId.collectAsState()
    val desktopIcons by viewModel.desktopIcons.collectAsState()
    val selectedIconId by viewModel.selectedIconId.collectAsState()
    val contextMenuPos by viewModel.desktopContextMenuPos.collectAsState()
    val wallpaper by viewModel.wallpaper.collectAsState()
    val accentColor by viewModel.accentColor.collectAsState()

    // Clock & System states
    val currentTime by viewModel.currentTime.collectAsState()
    val currentDate by viewModel.currentDate.collectAsState()
    val isDarkMode by viewModel.isDarkMode.collectAsState()
    val nightLight by viewModel.nightLight.collectAsState()
    val wifiEnabled by viewModel.wifiEnabled.collectAsState()
    val bluetoothEnabled by viewModel.bluetoothEnabled.collectAsState()
    val masterVolume by viewModel.masterVolume.collectAsState()
    val brightness by viewModel.brightness.collectAsState()
    val notifications by viewModel.notifications.collectAsState()

    // Flyouts state
    val isStartMenuOpen by viewModel.isStartMenuOpen.collectAsState()
    val isActionCenterOpen by viewModel.isActionCenterOpen.collectAsState()
    val isTaskViewOpen by viewModel.isTaskViewOpen.collectAsState()
    val isCalendarFlyoutOpen by viewModel.isCalendarFlyoutOpen.collectAsState()
    val isVolumeFlyoutOpen by viewModel.isVolumeFlyoutOpen.collectAsState()
    val isNetworkFlyoutOpen by viewModel.isNetworkFlyoutOpen.collectAsState()

    val pointerState by viewModel.pointerState.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clipToBounds()
            .testTag("windows_desktop_root")
    ) {
        // 1. Desktop Wallpaper Layer
        when (wallpaper) {
            WallpaperOption.HERO -> {
                Image(
                    painter = painterResource(id = R.drawable.win10_hero),
                    contentDescription = "Windows 10 Hero Wallpaper",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            WallpaperOption.BEACH -> {
                Image(
                    painter = painterResource(id = R.drawable.win10_beach),
                    contentDescription = "Windows Spotlight Beach Wallpaper",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            WallpaperOption.DARK_MINIMAL -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            androidx.compose.ui.graphics.Brush.radialGradient(
                                colors = listOf(Color(0xFF1E293B), Color(0xFF0F172A), Color(0xFF020617))
                            )
                        )
                )
            }
            WallpaperOption.CLASSIC_BLUE -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            androidx.compose.ui.graphics.Brush.radialGradient(
                                colors = listOf(Color(0xFF0078D7), Color(0xFF005A9E), Color(0xFF004578))
                            )
                        )
                )
            }
        }

        // Top Status Bar (Professional Polish Header)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.Black.copy(alpha = 0.40f))
                .padding(horizontal = 16.dp, vertical = 4.dp)
                .zIndex(70f),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = currentTime.ifEmpty { "9:41 AM" },
                color = Color.White,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    Icons.Default.SignalCellularAlt,
                    contentDescription = "Signal",
                    tint = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.size(13.dp)
                )
                Icon(
                    if (wifiEnabled) Icons.Default.Wifi else Icons.Default.WifiOff,
                    contentDescription = "Wi-Fi",
                    tint = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.size(13.dp)
                )
                Icon(
                    Icons.Default.BatteryFull,
                    contentDescription = "Battery",
                    tint = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.size(13.dp)
                )
            }
        }

        // 2. Desktop Icons Layer
        DesktopIconView(
            viewModel = viewModel,
            desktopIcons = desktopIcons,
            selectedIconId = selectedIconId,
            accentColor = accentColor,
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 26.dp)
        )

        // 3. Desktop Right-Click Context Menu
        DesktopContextMenu(
            position = contextMenuPos,
            viewModel = viewModel,
            modifier = Modifier.zIndex(80f)
        )

        // 4. Open Windows Layer (Sorted by zIndex)
        val sortedWindows = remember(windows) { windows.sortedBy { it.zIndex } }
        sortedWindows.forEach { windowItem ->
            val isFocused = windowItem.id == focusedWindowId

            WindowFrame(
                window = windowItem,
                isFocused = isFocused,
                viewModel = viewModel,
                accentColor = accentColor,
                modifier = Modifier.zIndex(windowItem.zIndex)
            ) {
                when (windowItem.appType) {
                    AppType.FILE_EXPLORER -> {
                        FileExplorerApp(
                            viewModel = viewModel,
                            initialPath = windowItem.customData as? String
                        )
                    }
                    AppType.NOTEPAD -> {
                        NotepadApp(
                            viewModel = viewModel,
                            file = windowItem.customData as? VirtualFile
                        )
                    }
                    AppType.CALCULATOR -> {
                        CalculatorApp()
                    }
                    AppType.PAINT -> {
                        PaintApp(viewModel = viewModel)
                    }
                    AppType.COMMAND_PROMPT -> {
                        CommandPromptApp(
                            viewModel = viewModel,
                            windowId = windowItem.id
                        )
                    }
                    AppType.EDGE_BROWSER -> {
                        EdgeBrowserApp(viewModel = viewModel)
                    }
                    AppType.TASK_MANAGER -> {
                        TaskManagerApp(viewModel = viewModel)
                    }
                    AppType.SETTINGS -> {
                        SettingsApp(viewModel = viewModel)
                    }
                    AppType.MINESWEEPER -> {
                        MinesweeperApp()
                    }
                    AppType.PHOTOS -> {
                        PhotosApp(
                            viewModel = viewModel,
                            file = windowItem.customData as? VirtualFile
                        )
                    }
                    AppType.MEDIA_PLAYER -> {
                        MediaPlayerApp(
                            viewModel = viewModel,
                            file = windowItem.customData as? VirtualFile
                        )
                    }
                }
            }
        }

        // 5. Task View Overlay
        if (isTaskViewOpen) {
            TaskViewOverlay(
                viewModel = viewModel,
                windows = windows,
                modifier = Modifier
                    .fillMaxSize()
                    .zIndex(90f)
            )
        }

        // 6. Start Menu Overlay
        StartMenu(
            isOpen = isStartMenuOpen,
            viewModel = viewModel,
            accentColor = accentColor,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(bottom = 46.dp)
                .zIndex(95f)
        )

        // 7. Action Center Overlay
        ActionCenter(
            isOpen = isActionCenterOpen,
            viewModel = viewModel,
            notifications = notifications,
            wifiEnabled = wifiEnabled,
            bluetoothEnabled = bluetoothEnabled,
            isDarkMode = isDarkMode,
            nightLight = nightLight,
            brightness = brightness,
            accentColor = accentColor,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(bottom = 46.dp)
                .zIndex(95f)
        )

        // 8. System Flyouts (Calendar, Volume, Network)
        CalendarFlyout(
            isOpen = isCalendarFlyoutOpen,
            currentTime = currentTime,
            currentDate = currentDate,
            accentColor = accentColor,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 48.dp, end = 6.dp)
                .zIndex(95f)
        )

        VolumeFlyout(
            isOpen = isVolumeFlyoutOpen,
            masterVolume = masterVolume,
            accentColor = accentColor,
            onVolumeChange = { viewModel.setMasterVolume(it) },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 48.dp, end = 40.dp)
                .zIndex(95f)
        )

        NetworkFlyout(
            isOpen = isNetworkFlyoutOpen,
            wifiEnabled = wifiEnabled,
            accentColor = accentColor,
            onToggleWifi = { viewModel.toggleWifi() },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 48.dp, end = 80.dp)
                .zIndex(95f)
        )

        // 9. Windows 10 Taskbar (Bottom Dock)
        Taskbar(
            viewModel = viewModel,
            windows = windows,
            focusedWindowId = focusedWindowId,
            currentTime = currentTime,
            currentDate = currentDate,
            isStartOpen = isStartMenuOpen,
            isActionCenterOpen = isActionCenterOpen,
            wifiEnabled = wifiEnabled,
            masterVolume = masterVolume,
            unreadNotificationsCount = notifications.size,
            accentColor = accentColor,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .zIndex(90f)
        )

        // 10. Virtual Pointer & Separated Touchpad Controller Overlay
        VirtualPointerOverlay(
            viewModel = viewModel,
            pointerState = pointerState,
            modifier = Modifier
                .fillMaxSize()
                .zIndex(100f)
        )
    }
}
