package com.example.model

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class AppType(
    val title: String,
    val defaultWidth: Dp,
    val defaultHeight: Dp,
    val allowMultipleInstances: Boolean = false
) {
    FILE_EXPLORER("File Explorer", 340.dp, 260.dp, true),
    NOTEPAD("Notepad", 320.dp, 240.dp, true),
    CALCULATOR("Calculator", 280.dp, 360.dp, false),
    PAINT("Paint", 360.dp, 280.dp, false),
    COMMAND_PROMPT("Command Prompt", 350.dp, 240.dp, true),
    EDGE_BROWSER("Microsoft Edge", 360.dp, 300.dp, true),
    TASK_MANAGER("Task Manager", 320.dp, 270.dp, false),
    SETTINGS("Settings", 350.dp, 300.dp, false),
    MINESWEEPER("Minesweeper", 280.dp, 340.dp, false),
    PHOTOS("Photos", 340.dp, 280.dp, false),
    MEDIA_PLAYER("Groove Music", 320.dp, 260.dp, false)
}

enum class WindowDisplayState {
    NORMAL,
    MAXIMIZED,
    MINIMIZED
}

data class WindowItem(
    val id: String,
    val appType: AppType,
    val title: String,
    val x: Float, // in Dp or relative coordinate
    val y: Float,
    val width: Float,
    val height: Float,
    val displayState: WindowDisplayState = WindowDisplayState.NORMAL,
    val zIndex: Float = 1f,
    val customData: Any? = null
)

data class DesktopIcon(
    val id: String,
    val title: String,
    val appType: AppType,
    val gridCol: Int,
    val gridRow: Int,
    val customPayload: String? = null
)

data class SystemNotification(
    val id: String,
    val title: String,
    val message: String,
    val time: String,
    val source: String,
    val isRead: Boolean = false
)
