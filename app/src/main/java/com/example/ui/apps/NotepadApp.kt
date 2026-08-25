package com.example.ui.apps

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.VirtualFile
import com.example.viewmodel.WindowsDesktopViewModel

@Composable
fun NotepadApp(
    viewModel: WindowsDesktopViewModel,
    file: VirtualFile? = null,
    modifier: Modifier = Modifier
) {
    var textContent by remember { mutableStateOf(file?.content ?: "Welcome to Notepad.\nType your notes here...") }
    var fileName by remember { mutableStateOf(file?.name ?: "Untitled.txt") }
    var filePath by remember { mutableStateOf(file?.path ?: "C:/Users/Administrator/Documents") }
    var showSavedSnackbar by remember { mutableStateOf(false) }
    var showMenuDropdown by remember { mutableStateOf(false) }

    val lineCount = textContent.lines().size
    val charCount = textContent.length

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF22222A))
    ) {
        // Menu Bar (File, Edit, Format, View, Help)
        Surface(
            color = Color(0xFF1B1B22),
            modifier = Modifier.fillMaxWidth().height(26.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxSize().padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box {
                    Text(
                        text = "File",
                        color = Color.White,
                        fontSize = 11.sp,
                        modifier = Modifier
                            .clickable { showMenuDropdown = true }
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    )

                    DropdownMenu(
                        expanded = showMenuDropdown,
                        onDismissRequest = { showMenuDropdown = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("New", fontSize = 11.sp) },
                            onClick = {
                                textContent = ""
                                fileName = "Untitled.txt"
                                showMenuDropdown = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Save", fontSize = 11.sp) },
                            onClick = {
                                viewModel.saveTextFile(filePath, fileName, textContent)
                                showSavedSnackbar = true
                                showMenuDropdown = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Clear", fontSize = 11.sp) },
                            onClick = {
                                textContent = ""
                                showMenuDropdown = false
                            }
                        )
                    }
                }

                Text(
                    text = "Edit",
                    color = Color.LightGray,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
                Text(
                    text = "Format",
                    color = Color.LightGray,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
                Text(
                    text = "View",
                    color = Color.LightGray,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
                Text(
                    text = "Help",
                    color = Color.LightGray,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )

                Spacer(modifier = Modifier.weight(1f))

                // Quick Save Action
                TextButton(
                    onClick = {
                        viewModel.saveTextFile(filePath, fileName, textContent)
                        showSavedSnackbar = true
                    },
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                    modifier = Modifier.height(22.dp)
                ) {
                    Text("Save File", fontSize = 10.sp, color = Color(0xFF90CAF9))
                }
            }
        }

        // Text Area
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            BasicTextField(
                value = textContent,
                onValueChange = { textContent = it },
                textStyle = TextStyle(
                    color = Color.White,
                    fontSize = 13.sp,
                    fontFamily = FontFamily.Monospace,
                    lineHeight = 18.sp
                ),
                cursorBrush = SolidColor(Color.White),
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("notepad_text_input")
            )
        }

        // Status Bar
        Surface(
            color = Color(0xFF181820),
            modifier = Modifier.fillMaxWidth().height(22.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (showSavedSnackbar) "Saved to $fileName!" else "$fileName",
                    color = if (showSavedSnackbar) Color(0xFF81C784) else Color.Gray,
                    fontSize = 9.sp
                )
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text(text = "Ln $lineCount, Col $charCount", color = Color.Gray, fontSize = 9.sp)
                    Text(text = "100%", color = Color.Gray, fontSize = 9.sp)
                    Text(text = "Windows (CRLF)", color = Color.Gray, fontSize = 9.sp)
                    Text(text = "UTF-8", color = Color.Gray, fontSize = 9.sp)
                }
            }
        }
    }
}
