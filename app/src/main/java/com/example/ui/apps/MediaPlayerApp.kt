package com.example.ui.apps

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.VirtualFile
import com.example.viewmodel.WindowsDesktopViewModel
import kotlinx.coroutines.delay

data class SongTrack(
    val id: String,
    val title: String,
    val artist: String,
    val album: String,
    val durationSeconds: Int
)

@Composable
fun MediaPlayerApp(
    viewModel: WindowsDesktopViewModel,
    file: VirtualFile? = null,
    modifier: Modifier = Modifier
) {
    val playlist = remember {
        listOf(
            SongTrack("s1", "Windows 10 Synth Wave", "Microsoft Sound Team", "Windows Groove Collection", 215),
            SongTrack("s2", "Cyberpunk Neon Drive", "Retrowave Producer", "Midnight Odyssey", 198),
            SongTrack("s3", "Lofi Chill Coding Beats", "Ambient Pulse", "Focus Sessions Vol 1", 240),
            SongTrack("s4", "Chiptune 8-Bit Arcade", "Retro Pixel Hero", "Arcade Classics", 165)
        )
    }

    var currentTrackIndex by remember { mutableStateOf(0) }
    var isPlaying by remember { mutableStateOf(true) }
    var elapsedSeconds by remember { mutableStateOf(42) }
    var isShuffle by remember { mutableStateOf(false) }
    var isRepeat by remember { mutableStateOf(false) }

    val currentTrack = playlist[currentTrackIndex]

    LaunchedEffect(isPlaying) {
        while (isPlaying) {
            delay(1000)
            elapsedSeconds = (elapsedSeconds + 1) % (currentTrack.durationSeconds + 1)
            if (elapsedSeconds == currentTrack.durationSeconds) {
                currentTrackIndex = (currentTrackIndex + 1) % playlist.size
                elapsedSeconds = 0
            }
        }
    }

    fun formatTime(sec: Int): String {
        val m = sec / 60
        val s = sec % 60
        return String.format("%02d:%02d", m, s)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF181820))
    ) {
        // App Header
        Surface(
            color = Color(0xFF14141A),
            modifier = Modifier.fillMaxWidth().height(32.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.MusicNote, contentDescription = null, tint = Color(0xFFFFB74D), modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Groove Music", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }

        // Main Player Center Area
        Row(
            modifier = Modifier.weight(1f).fillMaxWidth().padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Album Art & Equalizer
            Surface(
                color = Color(0xFF22222E),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier.width(130.dp).fillMaxHeight()
            ) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(
                        modifier = Modifier
                            .size(70.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0xFF0078D7)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.GraphicEq, contentDescription = null, tint = Color.White, modifier = Modifier.size(36.dp))
                    }

                    // Dynamic Live Equalizer Bars
                    Canvas(modifier = Modifier.fillMaxWidth().height(32.dp)) {
                        val barCount = 8
                        val barW = (size.width / barCount) - 3f
                        for (i in 0 until barCount) {
                            val h = if (isPlaying) (10f + ((i * 13 + elapsedSeconds * 17) % 25)).dp.toPx() else 4.dp.toPx()
                            drawRect(
                                color = Color(0xFFFFB74D),
                                topLeft = Offset(i * (barW + 3f), size.height - h),
                                size = Size(barW, h)
                            )
                        }
                    }
                }
            }

            // Playlist Queue
            Surface(
                color = Color(0xFF1E1E28),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier.weight(1f).fillMaxHeight()
            ) {
                LazyColumn(modifier = Modifier.padding(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    items(playlist.indices.toList()) { idx ->
                        val track = playlist[idx]
                        val isCurrent = idx == currentTrackIndex

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(3.dp))
                                .background(if (isCurrent) Color(0xFF0078D7).copy(alpha = 0.35f) else Color.Transparent)
                                .clickable {
                                    currentTrackIndex = idx
                                    elapsedSeconds = 0
                                    isPlaying = true
                                }
                                .padding(horizontal = 6.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                if (isCurrent && isPlaying) Icons.Default.VolumeUp else Icons.Default.MusicNote,
                                contentDescription = null,
                                tint = if (isCurrent) Color(0xFFFFB74D) else Color.Gray,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(track.title, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Medium, maxLines = 1)
                                Text(track.artist, color = Color.Gray, fontSize = 8.5.sp, maxLines = 1)
                            }
                            Text(formatTime(track.durationSeconds), color = Color.Gray, fontSize = 8.5.sp)
                        }
                    }
                }
            }
        }

        // Bottom Controls: Progress & Playback Bar
        Surface(
            color = Color(0xFF14141C),
            modifier = Modifier.fillMaxWidth().height(62.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp, vertical = 2.dp),
                verticalArrangement = Arrangement.Center
            ) {
                // Progress slider & time
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(formatTime(elapsedSeconds), color = Color.Gray, fontSize = 8.5.sp)
                    Slider(
                        value = elapsedSeconds.toFloat(),
                        onValueChange = { elapsedSeconds = it.toInt() },
                        valueRange = 0f..currentTrack.durationSeconds.toFloat(),
                        colors = SliderDefaults.colors(thumbColor = Color(0xFFFFB74D), activeTrackColor = Color(0xFFFFB74D)),
                        modifier = Modifier.weight(1f).height(16.dp).padding(horizontal = 6.dp)
                    )
                    Text(formatTime(currentTrack.durationSeconds), color = Color.Gray, fontSize = 8.5.sp)
                }

                // Control Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            currentTrackIndex = (currentTrackIndex - 1 + playlist.size) % playlist.size
                            elapsedSeconds = 0
                        },
                        modifier = Modifier.size(26.dp)
                    ) {
                        Icon(Icons.Default.SkipPrevious, contentDescription = "Prev", tint = Color.White, modifier = Modifier.size(18.dp))
                    }

                    IconButton(
                        onClick = { isPlaying = !isPlaying },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            if (isPlaying) Icons.Default.PauseCircleFilled else Icons.Default.PlayCircleFilled,
                            contentDescription = "Play",
                            tint = Color(0xFFFFB74D),
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    IconButton(
                        onClick = {
                            currentTrackIndex = (currentTrackIndex + 1) % playlist.size
                            elapsedSeconds = 0
                        },
                        modifier = Modifier.size(26.dp)
                    ) {
                        Icon(Icons.Default.SkipNext, contentDescription = "Next", tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}
