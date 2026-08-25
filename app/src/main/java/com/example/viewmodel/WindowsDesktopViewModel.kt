package com.example.viewmodel

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.model.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

enum class WallpaperOption(val displayName: String, val resIdName: String, val isDark: Boolean) {
    HERO("Windows 10 Hero", "win10_hero", true),
    BEACH("Windows Spotlight Beach", "win10_beach", false),
    DARK_MINIMAL("Dark Minimalist", "solid_dark", true),
    CLASSIC_BLUE("Windows Classic Blue", "solid_blue", true)
}

data class ProcessInfo(
    val name: String,
    val pid: Int,
    val cpuUsage: Float,
    val memoryMb: Float,
    val diskMb: Float,
    val status: String = "Running"
)

class WindowsDesktopViewModel : ViewModel() {

    // --- Time & System ---
    private val _currentTime = MutableStateFlow("")
    val currentTime: StateFlow<String> = _currentTime.asStateFlow()

    private val _currentDate = MutableStateFlow("")
    val currentDate: StateFlow<String> = _currentDate.asStateFlow()

    // --- Personalization & Theme ---
    private val _wallpaper = MutableStateFlow(WallpaperOption.HERO)
    val wallpaper: StateFlow<WallpaperOption> = _wallpaper.asStateFlow()

    private val _accentColor = MutableStateFlow(Color(0xFF0078D7)) // Windows 10 Blue
    val accentColor: StateFlow<Color> = _accentColor.asStateFlow()

    private val _isDarkMode = MutableStateFlow(true)
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    private val _nightLight = MutableStateFlow(false)
    val nightLight: StateFlow<Boolean> = _nightLight.asStateFlow()

    private val _wifiEnabled = MutableStateFlow(true)
    val wifiEnabled: StateFlow<Boolean> = _wifiEnabled.asStateFlow()

    private val _bluetoothEnabled = MutableStateFlow(true)
    val bluetoothEnabled: StateFlow<Boolean> = _bluetoothEnabled.asStateFlow()

    private val _masterVolume = MutableStateFlow(80)
    val masterVolume: StateFlow<Int> = _masterVolume.asStateFlow()

    private val _brightness = MutableStateFlow(90)
    val brightness: StateFlow<Int> = _brightness.asStateFlow()

    // --- Pointer & Virtual Mouse ---
    private val _pointerState = MutableStateFlow(PointerState())
    val pointerState: StateFlow<PointerState> = _pointerState.asStateFlow()

    // --- Window Manager ---
    private val _windows = MutableStateFlow<List<WindowItem>>(emptyList())
    val windows: StateFlow<List<WindowItem>> = _windows.asStateFlow()

    private val _focusedWindowId = MutableStateFlow<String?>(null)
    val focusedWindowId: StateFlow<String?> = _focusedWindowId.asStateFlow()

    // --- Start Menu, Action Center, Flyouts ---
    private val _isStartMenuOpen = MutableStateFlow(false)
    val isStartMenuOpen: StateFlow<Boolean> = _isStartMenuOpen.asStateFlow()

    private val _isActionCenterOpen = MutableStateFlow(false)
    val isActionCenterOpen: StateFlow<Boolean> = _isActionCenterOpen.asStateFlow()

    private val _isCalendarFlyoutOpen = MutableStateFlow(false)
    val isCalendarFlyoutOpen: StateFlow<Boolean> = _isCalendarFlyoutOpen.asStateFlow()

    private val _isVolumeFlyoutOpen = MutableStateFlow(false)
    val isVolumeFlyoutOpen: StateFlow<Boolean> = _isVolumeFlyoutOpen.asStateFlow()

    private val _isNetworkFlyoutOpen = MutableStateFlow(false)
    val isNetworkFlyoutOpen: StateFlow<Boolean> = _isNetworkFlyoutOpen.asStateFlow()

    private val _isTaskViewOpen = MutableStateFlow(false)
    val isTaskViewOpen: StateFlow<Boolean> = _isTaskViewOpen.asStateFlow()

    // --- Desktop Icons & Context Menu ---
    private val _desktopIcons = MutableStateFlow<List<DesktopIcon>>(emptyList())
    val desktopIcons: StateFlow<List<DesktopIcon>> = _desktopIcons.asStateFlow()

    private val _selectedIconId = MutableStateFlow<String?>(null)
    val selectedIconId: StateFlow<String?> = _selectedIconId.asStateFlow()

    private val _desktopContextMenuPos = MutableStateFlow<Pair<Float, Float>?>(null)
    val desktopContextMenuPos: StateFlow<Pair<Float, Float>?> = _desktopContextMenuPos.asStateFlow()

    // --- Notifications ---
    private val _notifications = MutableStateFlow<List<SystemNotification>>(emptyList())
    val notifications: StateFlow<List<SystemNotification>> = _notifications.asStateFlow()

    // --- Virtual File System ---
    private val _virtualFiles = MutableStateFlow<List<VirtualFile>>(emptyList())
    val virtualFiles: StateFlow<List<VirtualFile>> = _virtualFiles.asStateFlow()

    // --- System Stats for Task Manager ---
    private val _cpuHistory = MutableStateFlow<List<Float>>(listOf(15f, 25f, 20f, 45f, 30f, 22f, 35f, 18f, 28f, 32f))
    val cpuHistory: StateFlow<List<Float>> = _cpuHistory.asStateFlow()

    private val _ramUsagePercent = MutableStateFlow(42f)
    val ramUsagePercent: StateFlow<Float> = _ramUsagePercent.asStateFlow()

    private val _processes = MutableStateFlow<List<ProcessInfo>>(emptyList())
    val processes: StateFlow<List<ProcessInfo>> = _processes.asStateFlow()

    // Screen dimension bounds for window & pointer clamping
    var screenWidthPx = 1080f
    var screenHeightPx = 1920f

    init {
        setupClockTicker()
        setupDesktopIcons()
        setupVirtualFileSystem()
        setupInitialNotifications()
        setupPerformanceSimulator()
    }

    private fun setupClockTicker() {
        viewModelScope.launch {
            val timeFormat = SimpleDateFormat("h:mm a", Locale.getDefault())
            val dateFormat = SimpleDateFormat("M/d/yyyy", Locale.getDefault())
            while (true) {
                val now = Date()
                _currentTime.value = timeFormat.format(now)
                _currentDate.value = dateFormat.format(now)
                delay(1000)
            }
        }
    }

    private fun setupDesktopIcons() {
        _desktopIcons.value = listOf(
            DesktopIcon("this_pc", "This PC", AppType.FILE_EXPLORER, 0, 0),
            DesktopIcon("recycle_bin", "Recycle Bin", AppType.FILE_EXPLORER, 0, 1, "C:/RecycleBin"),
            DesktopIcon("edge", "Microsoft Edge", AppType.EDGE_BROWSER, 0, 2),
            DesktopIcon("file_explorer", "File Explorer", AppType.FILE_EXPLORER, 0, 3),
            DesktopIcon("notepad", "Notepad", AppType.NOTEPAD, 0, 4),
            DesktopIcon("calculator", "Calculator", AppType.CALCULATOR, 1, 0),
            DesktopIcon("paint", "Paint", AppType.PAINT, 1, 1),
            DesktopIcon("cmd", "Command Prompt", AppType.COMMAND_PROMPT, 1, 2),
            DesktopIcon("taskmgr", "Task Manager", AppType.TASK_MANAGER, 1, 3),
            DesktopIcon("minesweeper", "Minesweeper", AppType.MINESWEEPER, 1, 4),
            DesktopIcon("photos", "Photos", AppType.PHOTOS, 2, 0),
            DesktopIcon("music", "Groove Music", AppType.MEDIA_PLAYER, 2, 1),
            DesktopIcon("settings", "Settings", AppType.SETTINGS, 2, 2)
        )
    }

    private fun setupVirtualFileSystem() {
        _virtualFiles.value = listOf(
            VirtualFile("f1", "Documents", "C:/Users/Administrator/Documents", true, FileType.FOLDER),
            VirtualFile("f2", "Pictures", "C:/Users/Administrator/Pictures", true, FileType.FOLDER),
            VirtualFile("f3", "Downloads", "C:/Users/Administrator/Downloads", true, FileType.FOLDER),
            VirtualFile("f4", "Desktop", "C:/Users/Administrator/Desktop", true, FileType.FOLDER),
            VirtualFile(
                "doc1", "Welcome_to_Windows_10.txt", "C:/Users/Administrator/Documents", false, FileType.TEXT,
                "Welcome to Windows 10 Simulator for Android!\n\nFeatures:\n- Realistic multi-window desktop interface\n- Virtual separated pointer & trackpad controls\n- Authentic built-in applications (Paint, Notepad, Edge, Calculator, CMD, Minesweeper, etc.)\n- Fully customizable themes and personalization.",
                512, "2026-08-21 08:00 AM"
            ),
            VirtualFile(
                "doc2", "Shortcut_Tips.txt", "C:/Users/Administrator/Documents", false, FileType.TEXT,
                "Tips for using the Virtual Pointer:\n1. Use the on-screen Trackpad at the bottom right to slide your finger and navigate the cursor smoothly.\n2. Tap LMB for Left Click, RMB for Right Click context menu.\n3. Hold [DRAG] to move windows or draw in Paint!\n4. Double click any icon to launch its application.",
                320, "2026-08-21 08:30 AM"
            ),
            VirtualFile(
                "pic1", "Hero_Wallpaper.jpg", "C:/Users/Administrator/Pictures", false, FileType.IMAGE,
                "win10_hero", 204800, "2026-08-21 09:00 AM"
            ),
            VirtualFile(
                "pic2", "Beach_Spotlight.jpg", "C:/Users/Administrator/Pictures", false, FileType.IMAGE,
                "win10_beach", 245000, "2026-08-21 09:15 AM"
            ),
            VirtualFile(
                "mus1", "Retro_Synthwave_Pulse.mp3", "C:/Users/Administrator/Music", false, FileType.AUDIO,
                "track_1", 3450000, "2026-08-21 09:30 AM"
            )
        )
    }

    private fun setupInitialNotifications() {
        _notifications.value = listOf(
            SystemNotification(
                "n1", "Windows Security",
                "Your device is secure. Windows Defender antivirus definition is up to date.",
                "10:00 AM", "Windows Defender"
            ),
            SystemNotification(
                "n2", "Virtual Pointer Ready",
                "Separated pointer trackpad is active. Touch the touchpad to control cursor.",
                "10:15 AM", "Input System"
            )
        )
    }

    private fun setupPerformanceSimulator() {
        _processes.value = listOf(
            ProcessInfo("System", 4, 1.2f, 180.5f, 0.1f),
            ProcessInfo("Desktop Window Manager", 812, 3.8f, 210.4f, 0.4f),
            ProcessInfo("Windows Explorer", 1204, 2.5f, 160.2f, 0.2f),
            ProcessInfo("Microsoft Edge", 3410, 8.4f, 420.0f, 1.2f),
            ProcessInfo("Groove Music", 4820, 1.5f, 95.0f, 0.0f),
            ProcessInfo("Windows Defender", 2980, 0.8f, 140.0f, 0.1f)
        )

        viewModelScope.launch {
            while (true) {
                delay(2000)
                val newCpu = (12..48).random().toFloat()
                val current = _cpuHistory.value.toMutableList()
                if (current.size > 12) current.removeAt(0)
                current.add(newCpu)
                _cpuHistory.value = current
                _ramUsagePercent.value = 38f + (newCpu * 0.2f)
            }
        }
    }

    // --- Pointer Control Methods ---
    fun movePointerDelta(dx: Float, dy: Float) {
        _pointerState.update { current ->
            val sens = current.sensitivity
            val newX = (current.x + dx * sens).coerceIn(0f, screenWidthPx)
            val newY = (current.y + dy * sens).coerceIn(0f, screenHeightPx)
            current.copy(x = newX, y = newY)
        }
    }

    fun setPointerPosition(x: Float, y: Float) {
        _pointerState.update { it.copy(x = x.coerceIn(0f, screenWidthPx), y = y.coerceIn(0f, screenHeightPx)) }
    }

    fun setCursorType(type: CursorType) {
        _pointerState.update { it.copy(cursorType = type) }
    }

    fun setPointerSensitivity(sens: Float) {
        _pointerState.update { it.copy(sensitivity = sens) }
    }

    fun setTrackpadPosition(pos: TrackpadPosition) {
        _pointerState.update { it.copy(trackpadPosition = pos) }
    }

    fun toggleDragLock() {
        _pointerState.update { it.copy(isDragLocked = !it.isDragLocked) }
    }

    fun toggleVirtualTrackpad() {
        _pointerState.update { it.copy(showVirtualTrackpad = !it.showVirtualTrackpad) }
    }

    // --- Window Operations ---
    fun openApp(appType: AppType, customData: Any? = null) {
        closeFlyouts()
        val currentWindows = _windows.value.toMutableList()
        val existing = currentWindows.find { it.appType == appType && !appType.allowMultipleInstances }

        if (existing != null) {
            // Restore and bring to front
            val maxZ = (currentWindows.maxOfOrNull { it.zIndex } ?: 1f) + 1f
            _windows.value = currentWindows.map {
                if (it.id == existing.id) {
                    it.copy(
                        displayState = WindowDisplayState.NORMAL,
                        zIndex = maxZ,
                        customData = customData ?: it.customData
                    )
                } else it
            }
            _focusedWindowId.value = existing.id
            return
        }

        // Create new window
        val count = currentWindows.size
        val cascadeOffset = (count % 5) * 30f
        val newWidth = (screenWidthPx * 0.85f).coerceAtMost(560f).coerceAtLeast(320f)
        val newHeight = (screenHeightPx * 0.55f).coerceAtMost(600f).coerceAtLeast(280f)
        val startX = (40f + cascadeOffset).coerceAtMost(screenWidthPx - newWidth - 20f).coerceAtLeast(10f)
        val startY = (50f + cascadeOffset).coerceAtMost(screenHeightPx - newHeight - 80f).coerceAtLeast(20f)
        val maxZ = (currentWindows.maxOfOrNull { it.zIndex } ?: 1f) + 1f

        val newWindow = WindowItem(
            id = "${appType.name}_${System.currentTimeMillis()}",
            appType = appType,
            title = appType.title,
            x = startX,
            y = startY,
            width = newWidth,
            height = newHeight,
            displayState = WindowDisplayState.NORMAL,
            zIndex = maxZ,
            customData = customData
        )

        _windows.value = currentWindows + newWindow
        _focusedWindowId.value = newWindow.id
    }

    fun focusWindow(id: String) {
        closeFlyouts()
        val currentWindows = _windows.value
        val maxZ = (currentWindows.maxOfOrNull { it.zIndex } ?: 1f) + 1f
        _windows.value = currentWindows.map {
            if (it.id == id) it.copy(zIndex = maxZ) else it
        }
        _focusedWindowId.value = id
    }

    fun closeWindow(id: String) {
        _windows.value = _windows.value.filter { it.id != id }
        if (_focusedWindowId.value == id) {
            _focusedWindowId.value = _windows.value.maxByOrNull { it.zIndex }?.id
        }
    }

    fun minimizeWindow(id: String) {
        _windows.value = _windows.value.map {
            if (it.id == id) it.copy(displayState = WindowDisplayState.MINIMIZED) else it
        }
        if (_focusedWindowId.value == id) {
            _focusedWindowId.value = _windows.value.filter { it.displayState != WindowDisplayState.MINIMIZED }
                .maxByOrNull { it.zIndex }?.id
        }
    }

    fun toggleMaximizeWindow(id: String) {
        _windows.value = _windows.value.map {
            if (it.id == id) {
                val nextState = if (it.displayState == WindowDisplayState.MAXIMIZED) {
                    WindowDisplayState.NORMAL
                } else {
                    WindowDisplayState.MAXIMIZED
                }
                it.copy(displayState = nextState)
            } else it
        }
        focusWindow(id)
    }

    fun updateWindowPosition(id: String, dx: Float, dy: Float) {
        _windows.value = _windows.value.map {
            if (it.id == id && it.displayState == WindowDisplayState.NORMAL) {
                val newX = (it.x + dx).coerceIn(0f, screenWidthPx - 100f)
                val newY = (it.y + dy).coerceIn(0f, screenHeightPx - 100f)
                it.copy(x = newX, y = newY)
            } else it
        }
    }

    fun updateWindowSize(id: String, dw: Float, dh: Float) {
        _windows.value = _windows.value.map {
            if (it.id == id && it.displayState == WindowDisplayState.NORMAL) {
                val newW = (it.width + dw).coerceIn(240f, screenWidthPx)
                val newH = (it.height + dh).coerceIn(180f, screenHeightPx - 60f)
                it.copy(width = newW, height = newH)
            } else it
        }
    }

    fun updateWindowCustomData(id: String, data: Any?) {
        _windows.value = _windows.value.map {
            if (it.id == id) it.copy(customData = data) else it
        }
    }

    fun showDesktop() {
        // Toggle minimize all
        val allMinimized = _windows.value.all { it.displayState == WindowDisplayState.MINIMIZED }
        _windows.value = _windows.value.map {
            it.copy(displayState = if (allMinimized) WindowDisplayState.NORMAL else WindowDisplayState.MINIMIZED)
        }
        closeFlyouts()
    }

    // --- Taskbar & Start Menu toggles ---
    fun toggleStartMenu() {
        val newState = !_isStartMenuOpen.value
        closeFlyouts()
        _isStartMenuOpen.value = newState
    }

    fun toggleActionCenter() {
        val newState = !_isActionCenterOpen.value
        closeFlyouts()
        _isActionCenterOpen.value = newState
    }

    fun toggleCalendarFlyout() {
        val newState = !_isCalendarFlyoutOpen.value
        closeFlyouts()
        _isCalendarFlyoutOpen.value = newState
    }

    fun toggleVolumeFlyout() {
        val newState = !_isVolumeFlyoutOpen.value
        closeFlyouts()
        _isVolumeFlyoutOpen.value = newState
    }

    fun toggleNetworkFlyout() {
        val newState = !_isNetworkFlyoutOpen.value
        closeFlyouts()
        _isNetworkFlyoutOpen.value = newState
    }

    fun toggleTaskView() {
        val newState = !_isTaskViewOpen.value
        closeFlyouts()
        _isTaskViewOpen.value = newState
    }

    fun closeFlyouts() {
        _isStartMenuOpen.value = false
        _isActionCenterOpen.value = false
        _isCalendarFlyoutOpen.value = false
        _isVolumeFlyoutOpen.value = false
        _isNetworkFlyoutOpen.value = false
        _isTaskViewOpen.value = false
        _desktopContextMenuPos.value = null
    }

    // --- Context Menu & Selection ---
    fun selectDesktopIcon(id: String?) {
        _selectedIconId.value = id
        _desktopContextMenuPos.value = null
    }

    fun openDesktopContextMenu(x: Float, y: Float) {
        closeFlyouts()
        _desktopContextMenuPos.value = Pair(x, y)
    }

    fun closeDesktopContextMenu() {
        _desktopContextMenuPos.value = null
    }

    // --- Personalization ---
    fun setWallpaper(wall: WallpaperOption) {
        _wallpaper.value = wall
    }

    fun setAccentColor(color: Color) {
        _accentColor.value = color
    }

    fun toggleDarkMode() {
        _isDarkMode.value = !_isDarkMode.value
    }

    fun toggleNightLight() {
        _nightLight.value = !_nightLight.value
    }

    fun toggleWifi() {
        _wifiEnabled.value = !_wifiEnabled.value
    }

    fun toggleBluetooth() {
        _bluetoothEnabled.value = !_bluetoothEnabled.value
    }

    fun setMasterVolume(vol: Int) {
        _masterVolume.value = vol.coerceIn(0, 100)
    }

    fun setBrightness(b: Int) {
        _brightness.value = b.coerceIn(0, 100)
    }

    fun clearNotifications() {
        _notifications.value = emptyList()
    }

    fun removeNotification(id: String) {
        _notifications.value = _notifications.value.filter { it.id != id }
    }

    // --- File Operations ---
    fun saveTextFile(path: String, name: String, content: String) {
        val existingIndex = _virtualFiles.value.indexOfFirst { it.path == path && it.name == name }
        if (existingIndex >= 0) {
            val updated = _virtualFiles.value.toMutableList()
            updated[existingIndex] = updated[existingIndex].copy(
                content = content,
                sizeBytes = content.toByteArray().size.toLong(),
                modifiedDate = SimpleDateFormat("yyyy-MM-dd hh:mm a", Locale.getDefault()).format(Date())
            )
            _virtualFiles.value = updated
        } else {
            val newFile = VirtualFile(
                id = "doc_${System.currentTimeMillis()}",
                name = name,
                path = path,
                isDirectory = false,
                type = FileType.TEXT,
                content = content,
                sizeBytes = content.toByteArray().size.toLong(),
                modifiedDate = SimpleDateFormat("yyyy-MM-dd hh:mm a", Locale.getDefault()).format(Date())
            )
            _virtualFiles.value = _virtualFiles.value + newFile
        }
    }

    fun createFolder(path: String, folderName: String) {
        val newFolder = VirtualFile(
            id = "f_${System.currentTimeMillis()}",
            name = folderName,
            path = "$path/$folderName",
            isDirectory = true,
            type = FileType.FOLDER,
            modifiedDate = SimpleDateFormat("yyyy-MM-dd hh:mm a", Locale.getDefault()).format(Date())
        )
        _virtualFiles.value = _virtualFiles.value + newFolder
    }

    fun deleteFile(id: String) {
        _virtualFiles.value = _virtualFiles.value.filter { it.id != id }
    }

    fun endProcess(pid: Int) {
        _processes.value = _processes.value.filter { it.pid != pid }
    }
}
