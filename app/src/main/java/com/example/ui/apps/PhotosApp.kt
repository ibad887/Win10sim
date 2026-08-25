package com.example.ui.apps

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.VirtualFile
import com.example.viewmodel.WallpaperOption
import com.example.viewmodel.WindowsDesktopViewModel

data class PhotoItem(
    val title: String,
    val resId: Int,
    val wallpaperOption: WallpaperOption? = null
)

@Composable
fun PhotosApp(
    viewModel: WindowsDesktopViewModel,
    file: VirtualFile? = null,
    modifier: Modifier = Modifier
) {
    val photoItems = remember {
        listOf(
            PhotoItem("Windows 10 Hero", R.drawable.win10_hero, WallpaperOption.HERO),
            PhotoItem("Spotlight Beach", R.drawable.win10_beach, WallpaperOption.BEACH),
            PhotoItem("Windows Icon Logo", R.drawable.ic_win10_app, null)
        )
    }

    var selectedIndex by remember { mutableStateOf(0) }
    var rotationAngle by remember { mutableStateOf(0f) }
    var zoomScale by remember { mutableStateOf(1.0f) }
    var showWallpaperSetSnackbar by remember { mutableStateOf(false) }

    val currentPhoto = photoItems.getOrNull(selectedIndex) ?: photoItems.first()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF14141A))
    ) {
        // Photos Top Action Bar
        Surface(
            color = Color(0xFF1E1E28),
            modifier = Modifier.fillMaxWidth().height(36.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(currentPhoto.title, color = Color.White, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    // Zoom In
                    IconButton(onClick = { zoomScale = (zoomScale + 0.2f).coerceAtMost(2.5f) }, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Default.ZoomIn, contentDescription = "Zoom In", tint = Color.LightGray, modifier = Modifier.size(16.dp))
                    }
                    // Zoom Out
                    IconButton(onClick = { zoomScale = (zoomScale - 0.2f).coerceAtLeast(0.6f) }, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Default.ZoomOut, contentDescription = "Zoom Out", tint = Color.LightGray, modifier = Modifier.size(16.dp))
                    }
                    // Rotate
                    IconButton(onClick = { rotationAngle = (rotationAngle + 90f) % 360f }, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Default.RotateRight, contentDescription = "Rotate", tint = Color.LightGray, modifier = Modifier.size(16.dp))
                    }
                    // Set as Wallpaper button
                    if (currentPhoto.wallpaperOption != null) {
                        Button(
                            onClick = {
                                viewModel.setWallpaper(currentPhoto.wallpaperOption)
                                showWallpaperSetSnackbar = true
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0078D7)),
                            shape = RoundedCornerShape(3.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                            modifier = Modifier.height(24.dp)
                        ) {
                            Text("Set as Wallpaper", fontSize = 9.sp)
                        }
                    }
                }
            }
        }

        // Main Image Viewer Viewport
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(Color(0xFF0F0F14)),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = currentPhoto.resId),
                contentDescription = currentPhoto.title,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp)
                    .rotate(rotationAngle)
            )

            // Previous button
            IconButton(
                onClick = {
                    selectedIndex = (selectedIndex - 1 + photoItems.size) % photoItems.size
                    rotationAngle = 0f
                    zoomScale = 1.0f
                },
                modifier = Modifier.align(Alignment.CenterStart).size(36.dp)
            ) {
                Icon(Icons.Default.ChevronLeft, contentDescription = "Prev", tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(28.dp))
            }

            // Next button
            IconButton(
                onClick = {
                    selectedIndex = (selectedIndex + 1) % photoItems.size
                    rotationAngle = 0f
                    zoomScale = 1.0f
                },
                modifier = Modifier.align(Alignment.CenterEnd).size(36.dp)
            ) {
                Icon(Icons.Default.ChevronRight, contentDescription = "Next", tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(28.dp))
            }

            if (showWallpaperSetSnackbar) {
                Surface(
                    color = Color(0xFF1B5E20),
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 12.dp)
                ) {
                    Text(
                        text = "Applied as Desktop Wallpaper!",
                        color = Color.White,
                        fontSize = 10.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }

        // Bottom Thumbnail Filmstrip
        Surface(
            color = Color(0xFF181822),
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            LazyRow(
                modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items(photoItems.indices.toList()) { idx ->
                    val item = photoItems[idx]
                    val isSelected = idx == selectedIndex
                    Surface(
                        shape = RoundedCornerShape(3.dp),
                        modifier = Modifier
                            .size(50.dp, 36.dp)
                            .clickable {
                                selectedIndex = idx
                                rotationAngle = 0f
                                zoomScale = 1.0f
                            }
                    ) {
                        Image(
                            painter = painterResource(id = item.resId),
                            contentDescription = item.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .background(if (isSelected) Color(0xFF0078D7) else Color.Transparent)
                        )
                    }
                }
            }
        }
    }
}
