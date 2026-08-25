package com.example.ui.apps

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppType
import com.example.model.FileType
import com.example.model.VirtualFile
import com.example.viewmodel.WindowsDesktopViewModel

@Composable
fun FileExplorerApp(
    viewModel: WindowsDesktopViewModel,
    initialPath: String? = null,
    modifier: Modifier = Modifier
) {
    var currentPath by remember {
        mutableStateOf(initialPath ?: "C:/Users/Administrator/Documents")
    }
    var selectedFileId by remember { mutableStateOf<String?>(null) }
    var newFolderNameDialog by remember { mutableStateOf(false) }
    var newFolderNameInput by remember { mutableStateOf("New Folder") }

    val virtualFiles by viewModel.virtualFiles.collectAsState()

    // Filter items in current directory
    val filesInCurrentPath = virtualFiles.filter { it.path == currentPath }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF1E1E26))
    ) {
        // 1. Ribbon Toolbar
        Surface(
            color = Color(0xFF262632),
            modifier = Modifier.fillMaxWidth().height(36.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxSize().padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RibbonButton(text = "New Folder", icon = Icons.Default.CreateNewFolder) {
                    newFolderNameDialog = true
                }
                Spacer(modifier = Modifier.width(4.dp))
                RibbonButton(text = "New Text", icon = Icons.Default.NoteAdd) {
                    viewModel.saveTextFile(currentPath, "Notes_${System.currentTimeMillis() % 1000}.txt", "")
                }
                Spacer(modifier = Modifier.width(4.dp))
                if (selectedFileId != null) {
                    RibbonButton(text = "Delete", icon = Icons.Default.Delete, tint = Color(0xFFE57373)) {
                        viewModel.deleteFile(selectedFileId!!)
                        selectedFileId = null
                    }
                }
            }
        }

        // 2. Navigation & Address Bar
        Surface(
            color = Color(0xFF1F1F2A),
            modifier = Modifier.fillMaxWidth().height(38.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxSize().padding(horizontal = 6.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Back Button
                IconButton(
                    onClick = {
                        val parts = currentPath.split("/")
                        if (parts.size > 2) {
                            currentPath = parts.dropLast(1).joinToString("/")
                        }
                    },
                    modifier = Modifier.size(26.dp)
                ) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.LightGray, modifier = Modifier.size(16.dp))
                }

                // Up Button
                IconButton(
                    onClick = {
                        val parts = currentPath.split("/")
                        if (parts.size > 1) {
                            currentPath = parts.dropLast(1).joinToString("/")
                        }
                    },
                    modifier = Modifier.size(26.dp)
                ) {
                    Icon(Icons.Default.ArrowUpward, contentDescription = "Up", tint = Color.LightGray, modifier = Modifier.size(16.dp))
                }

                Spacer(modifier = Modifier.width(4.dp))

                // Address Bar
                Surface(
                    color = Color(0xFF14141C),
                    shape = RoundedCornerShape(2.dp),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Folder, contentDescription = null, tint = Color(0xFFFFD54F), modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = currentPath.replace("/", " > "),
                            color = Color.White,
                            fontSize = 11.sp,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // 3. Main Workspace: Sidebar & File List
        Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
            // Left Quick Access Sidebar
            Surface(
                color = Color(0xFF191922),
                modifier = Modifier.width(130.dp).fillMaxHeight()
            ) {
                LazyColumn(modifier = Modifier.padding(vertical = 6.dp)) {
                    item {
                        Text(
                            text = "Quick Access",
                            color = Color.Gray,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    item {
                        SidebarNavRow(title = "Desktop", icon = Icons.Default.Computer) {
                            currentPath = "C:/Users/Administrator/Desktop"
                        }
                    }
                    item {
                        SidebarNavRow(title = "Documents", icon = Icons.Default.Description) {
                            currentPath = "C:/Users/Administrator/Documents"
                        }
                    }
                    item {
                        SidebarNavRow(title = "Pictures", icon = Icons.Default.PhotoLibrary) {
                            currentPath = "C:/Users/Administrator/Pictures"
                        }
                    }
                    item {
                        SidebarNavRow(title = "Downloads", icon = Icons.Default.Download) {
                            currentPath = "C:/Users/Administrator/Downloads"
                        }
                    }
                    item {
                        Divider(color = Color(0xFF2C2C3A), modifier = Modifier.padding(vertical = 4.dp))
                    }
                    item {
                        Text(
                            text = "This PC",
                            color = Color.Gray,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    item {
                        SidebarNavRow(title = "Local Disk (C:)", icon = Icons.Default.Storage) {
                            currentPath = "C:"
                        }
                    }
                }
            }

            // Right Main Files View
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(8.dp)
            ) {
                if (filesInCurrentPath.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("This folder is empty.", color = Color.Gray, fontSize = 11.sp)
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(filesInCurrentPath) { file ->
                            val isSelected = file.id == selectedFileId

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(if (isSelected) Color(0xFF0078D7).copy(alpha = 0.35f) else Color.Transparent)
                                    .pointerInput(file.id) {
                                        detectTapGestures(
                                            onTap = { selectedFileId = file.id },
                                            onDoubleTap = {
                                                if (file.isDirectory) {
                                                    currentPath = file.path
                                                } else {
                                                    when (file.type) {
                                                        FileType.TEXT -> viewModel.openApp(AppType.NOTEPAD, file)
                                                        FileType.IMAGE -> viewModel.openApp(AppType.PHOTOS, file)
                                                        FileType.AUDIO -> viewModel.openApp(AppType.MEDIA_PLAYER, file)
                                                        else -> {}
                                                    }
                                                }
                                            }
                                        )
                                    }
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val icon = when (file.type) {
                                    FileType.FOLDER -> Icons.Default.Folder to Color(0xFFFFD54F)
                                    FileType.TEXT -> Icons.Default.Description to Color(0xFF64B5F6)
                                    FileType.IMAGE -> Icons.Default.Image to Color(0xFFBA68C8)
                                    FileType.AUDIO -> Icons.Default.Audiotrack to Color(0xFFFFB74D)
                                    else -> Icons.Default.InsertDriveFile to Color.LightGray
                                }

                                Icon(icon.first, contentDescription = null, tint = icon.second, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = file.name,
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = file.modifiedDate,
                                        color = Color.Gray,
                                        fontSize = 8.5.sp
                                    )
                                }
                                if (!file.isDirectory) {
                                    Text(
                                        text = "${file.sizeBytes / 1024 + 1} KB",
                                        color = Color.Gray,
                                        fontSize = 9.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Status Bar
        Surface(
            color = Color(0xFF181820),
            modifier = Modifier.fillMaxWidth().height(22.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${filesInCurrentPath.size} items",
                    color = Color.Gray,
                    fontSize = 9.sp
                )
            }
        }
    }

    if (newFolderNameDialog) {
        AlertDialog(
            onDismissRequest = { newFolderNameDialog = false },
            title = { Text("New Folder", fontSize = 14.sp) },
            text = {
                OutlinedTextField(
                    value = newFolderNameInput,
                    onValueChange = { newFolderNameInput = it },
                    singleLine = true
                )
            },
            confirmButton = {
                Button(onClick = {
                    if (newFolderNameInput.isNotBlank()) {
                        viewModel.createFolder(currentPath, newFolderNameInput.trim())
                    }
                    newFolderNameDialog = false
                }) {
                    Text("Create")
                }
            },
            dismissButton = {
                TextButton(onClick = { newFolderNameDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun RibbonButton(
    text: String,
    icon: ImageVector,
    tint: Color = Color.LightGray,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(3.dp))
            .clickable { onClick() }
            .padding(horizontal = 6.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(14.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text(text, color = Color.White, fontSize = 10.sp)
    }
}

@Composable
private fun SidebarNavRow(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = Color.LightGray, modifier = Modifier.size(14.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(title, color = Color.LightGray, fontSize = 10.5.sp)
    }
}
