package com.example.ui.apps

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viewmodel.ProcessInfo
import com.example.viewmodel.WindowsDesktopViewModel

@Composable
fun TaskManagerApp(
    viewModel: WindowsDesktopViewModel,
    modifier: Modifier = Modifier
) {
    var activeTab by remember { mutableStateOf(0) }
    var selectedPid by remember { mutableStateOf<Int?>(null) }

    val cpuHistory by viewModel.cpuHistory.collectAsState()
    val ramUsage by viewModel.ramUsagePercent.collectAsState()
    val processes by viewModel.processes.collectAsState()
    val currentCpu = cpuHistory.lastOrNull() ?: 20f

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF1E1E26))
    ) {
        // Tab Header: Processes | Performance | App history | Startup
        Surface(
            color = Color(0xFF181820),
            modifier = Modifier.fillMaxWidth().height(30.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxSize().padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf("Processes", "Performance", "App history", "Startup").forEachIndexed { idx, title ->
                    val isSelected = activeTab == idx
                    Text(
                        text = title,
                        color = if (isSelected) Color(0xFF90CAF9) else Color.LightGray,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        modifier = Modifier
                            .clickable { activeTab = idx }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }

        // Main Tab Content
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            when (activeTab) {
                0 -> {
                    // Processes Tab
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Table Header
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFF282836))
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Name", color = Color.LightGray, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.8f))
                            Text("CPU", color = Color.LightGray, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            Text("Memory", color = Color.LightGray, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.2f))
                            Text("Disk", color = Color.LightGray, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        }

                        // Process Rows
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            items(processes) { proc ->
                                val isSelected = proc.pid == selectedPid
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(if (isSelected) Color(0xFF0078D7).copy(alpha = 0.4f) else Color(0xFF22222E))
                                        .clickable { selectedPid = proc.pid }
                                        .padding(horizontal = 8.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(proc.name, color = Color.White, fontSize = 10.5.sp, maxLines = 1, modifier = Modifier.weight(1.8f))
                                    Text("${proc.cpuUsage}%", color = Color(0xFF90CAF9), fontSize = 10.sp, modifier = Modifier.weight(1f))
                                    Text("${proc.memoryMb.toInt()} MB", color = Color(0xFF81C784), fontSize = 10.sp, modifier = Modifier.weight(1.2f))
                                    Text("${proc.diskMb} MB/s", color = Color.LightGray, fontSize = 10.sp, modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }

                1 -> {
                    // Performance Tab
                    Row(modifier = Modifier.fillMaxSize()) {
                        // Left Nav: CPU & Memory cards
                        Column(
                            modifier = Modifier.width(110.dp).fillMaxHeight(),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                color = Color(0xFF242432),
                                shape = RoundedCornerShape(4.dp),
                                modifier = Modifier.fillMaxWidth().padding(4.dp)
                            ) {
                                Column(modifier = Modifier.padding(6.dp)) {
                                    Text("CPU", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    Text("${currentCpu.toInt()}% Usage", color = Color(0xFF0078D7), fontSize = 10.sp)
                                }
                            }

                            Surface(
                                color = Color(0xFF242432),
                                shape = RoundedCornerShape(4.dp),
                                modifier = Modifier.fillMaxWidth().padding(4.dp)
                            ) {
                                Column(modifier = Modifier.padding(6.dp)) {
                                    Text("Memory", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    Text("${ramUsage.toInt()}% (6.8/16 GB)", color = Color(0xFF81C784), fontSize = 9.sp)
                                }
                            }
                        }

                        // Right Graph & Details
                        Column(
                            modifier = Modifier.weight(1f).fillMaxHeight().padding(start = 8.dp)
                        ) {
                            Text("CPU 60-Second Utilization Graph", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            Spacer(modifier = Modifier.height(4.dp))

                            // Live Line Graph Canvas
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(100.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color(0xFF101018))
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    if (cpuHistory.size > 1) {
                                        val stepX = size.width / (cpuHistory.size - 1)
                                        val path = Path()
                                        cpuHistory.forEachIndexed { i, cpu ->
                                            val x = i * stepX
                                            val y = size.height - (cpu / 100f * size.height)
                                            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                                        }
                                        drawPath(
                                            path = path,
                                            color = Color(0xFF0078D7),
                                            style = Stroke(width = 2.5f, cap = StrokeCap.Round)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // Stats Grid
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Column {
                                    Text("Base speed:", color = Color.Gray, fontSize = 9.sp)
                                    Text("2.80 GHz", color = Color.White, fontSize = 10.sp)
                                }
                                Column {
                                    Text("Sockets / Cores:", color = Color.Gray, fontSize = 9.sp)
                                    Text("1 / 8 Cores", color = Color.White, fontSize = 10.sp)
                                }
                                Column {
                                    Text("Uptime:", color = Color.Gray, fontSize = 9.sp)
                                    Text("0:04:32:15", color = Color.White, fontSize = 10.sp)
                                }
                            }
                        }
                    }
                }

                else -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No data to display in this view.", color = Color.Gray, fontSize = 11.sp)
                    }
                }
            }
        }

        // Bottom Controls: End Task Button
        Surface(
            color = Color(0xFF181820),
            modifier = Modifier.fillMaxWidth().height(36.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Processes: ${processes.size}  |  CPU: ${currentCpu.toInt()}%",
                    color = Color.Gray,
                    fontSize = 10.sp
                )
                if (activeTab == 0 && selectedPid != null) {
                    Button(
                        onClick = {
                            viewModel.endProcess(selectedPid!!)
                            selectedPid = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F)),
                        shape = RoundedCornerShape(3.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                        modifier = Modifier.height(26.dp)
                    ) {
                        Text("End task", fontSize = 10.sp)
                    }
                }
            }
        }
    }
}
