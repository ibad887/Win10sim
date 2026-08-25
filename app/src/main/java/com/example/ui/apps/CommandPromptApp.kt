package com.example.ui.apps

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppType
import com.example.viewmodel.WindowsDesktopViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun CommandPromptApp(
    viewModel: WindowsDesktopViewModel,
    windowId: String,
    modifier: Modifier = Modifier
) {
    var outputLines by remember {
        mutableStateOf(
            listOf(
                "Microsoft Windows [Version 10.0.19045.3803]",
                "(c) Microsoft Corporation. All rights reserved.",
                "",
                "Type 'help' for a list of available commands."
            )
        )
    }
    var currentInput by remember { mutableStateOf("") }
    var currentPath by remember { mutableStateOf("C:\\Users\\Administrator") }
    var textColor by remember { mutableStateOf(Color(0xFFE0E0E0)) }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    fun executeCommand(cmdStr: String) {
        val trimmed = cmdStr.trim()
        val newLines = outputLines.toMutableList()
        newLines.add("$currentPath> $trimmed")

        val parts = trimmed.split(" ")
        val cmd = parts.firstOrNull()?.lowercase() ?: ""
        val args = parts.drop(1).joinToString(" ")

        when (cmd) {
            "help" -> {
                newLines.add("Supported commands:")
                newLines.add("  HELP         - Provides Help information for Windows commands.")
                newLines.add("  DIR          - Displays a list of files and subdirectories.")
                newLines.add("  CLS          - Clears the screen.")
                newLines.add("  ECHO [msg]   - Displays messages.")
                newLines.add("  VER          - Displays the Windows version.")
                newLines.add("  DATE / TIME  - Displays system date and time.")
                newLines.add("  SYSTEMINFO   - Displays operating system properties and config.")
                newLines.add("  PING [host]  - Sends ICMP Echo requests to network host.")
                newLines.add("  COLOR [code] - Sets console text color (a=green, b=cyan, c=red, e=yellow, f=white).")
                newLines.add("  CALC         - Launches Calculator.")
                newLines.add("  NOTEPAD      - Launches Notepad.")
                newLines.add("  PAINT        - Launches Paint.")
                newLines.add("  EXPLORER     - Launches File Explorer.")
                newLines.add("  TASKMGR      - Launches Task Manager.")
                newLines.add("  EXIT         - Quits the CMD.EXE program.")
            }
            "cls" -> {
                newLines.clear()
            }
            "ver" -> {
                newLines.add("Microsoft Windows [Version 10.0.19045.3803 Pro]")
            }
            "date" -> {
                newLines.add("The current date is: ${SimpleDateFormat("EEE MM/dd/yyyy", Locale.getDefault()).format(Date())}")
            }
            "time" -> {
                newLines.add("The current time is: ${SimpleDateFormat("HH:mm:ss.SS", Locale.getDefault()).format(Date())}")
            }
            "echo" -> {
                newLines.add(args)
            }
            "dir" -> {
                newLines.add(" Volume in drive C has no label.")
                newLines.add(" Volume Serial Number is 4C91-92A3")
                newLines.add(" Directory of $currentPath")
                newLines.add("")
                newLines.add("08/21/2026  10:00 AM    <DIR>          .")
                newLines.add("08/21/2026  10:00 AM    <DIR>          ..")
                newLines.add("08/21/2026  08:00 AM    <DIR>          Desktop")
                newLines.add("08/21/2026  08:30 AM    <DIR>          Documents")
                newLines.add("08/21/2026  09:00 AM    <DIR>          Pictures")
                newLines.add("08/21/2026  09:15 AM    <DIR>          Downloads")
                newLines.add("08/21/2026  08:00 AM               512 Welcome_to_Windows_10.txt")
                newLines.add("               1 File(s)            512 bytes")
                newLines.add("               6 Dir(s)  128,452,198,400 bytes free")
            }
            "systeminfo" -> {
                newLines.add("Host Name:                 WIN10-DESKTOP-SIM")
                newLines.add("OS Name:                   Microsoft Windows 10 Pro")
                newLines.add("OS Version:                10.0.19045 N/A Build 19045")
                newLines.add("System Type:               x64-based PC")
                newLines.add("Processor(s):              1 Processor(s) Installed. Intel64 Family 6")
                newLines.add("Total Physical Memory:     16,384 MB")
                newLines.add("Available Physical Memory: 9,512 MB")
                newLines.add("Virtual Pointer Engine:    Active (Separated Trackpad Mode)")
            }
            "ping" -> {
                val host = if (args.isNotBlank()) args else "google.com"
                newLines.add("Pinging $host [142.250.190.46] with 32 bytes of data:")
                newLines.add("Reply from 142.250.190.46: bytes=32 time=14ms TTL=116")
                newLines.add("Reply from 142.250.190.46: bytes=32 time=12ms TTL=116")
                newLines.add("Reply from 142.250.190.46: bytes=32 time=15ms TTL=116")
                newLines.add("Reply from 142.250.190.46: bytes=32 time=13ms TTL=116")
                newLines.add("Ping statistics for 142.250.190.46: Packets: Sent = 4, Received = 4, Lost = 0 (0% loss)")
            }
            "color" -> {
                when (args.lowercase()) {
                    "a" -> textColor = Color(0xFF00FF66)
                    "b" -> textColor = Color(0xFF00FFFF)
                    "c" -> textColor = Color(0xFFFF4444)
                    "e" -> textColor = Color(0xFFFFFF44)
                    "f" -> textColor = Color(0xFFFFFFFF)
                    else -> textColor = Color(0xFFE0E0E0)
                }
            }
            "calc" -> viewModel.openApp(AppType.CALCULATOR)
            "notepad" -> viewModel.openApp(AppType.NOTEPAD)
            "paint" -> viewModel.openApp(AppType.PAINT)
            "explorer" -> viewModel.openApp(AppType.FILE_EXPLORER)
            "taskmgr" -> viewModel.openApp(AppType.TASK_MANAGER)
            "exit" -> viewModel.closeWindow(windowId)
            "" -> {}
            else -> {
                newLines.add("'$trimmed' is not recognized as an internal or external command,")
                newLines.add("operable program or batch file.")
            }
        }

        outputLines = newLines
        currentInput = ""
        scope.launch {
            listState.animateScrollToItem((outputLines.size).coerceAtLeast(0))
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0C0C0C))
            .padding(8.dp)
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).fillMaxWidth()
        ) {
            items(outputLines) { line ->
                Text(
                    text = line,
                    color = textColor,
                    fontSize = 11.5.sp,
                    fontFamily = FontFamily.Monospace,
                    lineHeight = 15.sp
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$currentPath> ",
                        color = textColor,
                        fontSize = 11.5.sp,
                        fontFamily = FontFamily.Monospace
                    )
                    BasicTextField(
                        value = currentInput,
                        onValueChange = { currentInput = it },
                        textStyle = TextStyle(
                            color = textColor,
                            fontSize = 11.5.sp,
                            fontFamily = FontFamily.Monospace
                        ),
                        cursorBrush = SolidColor(textColor),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { executeCommand(currentInput) }),
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("cmd_input_field")
                    )
                }
            }
        }
    }
}
