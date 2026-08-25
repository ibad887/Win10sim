package com.example.ui.apps

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.FileType
import com.example.model.VirtualFile
import com.example.viewmodel.WindowsDesktopViewModel

enum class PaintTool {
    PENCIL,
    BRUSH,
    ERASER,
    RECTANGLE,
    CIRCLE,
    LINE
}

data class DrawnStroke(
    val points: List<Offset>,
    val color: Color,
    val strokeWidth: Float,
    val tool: PaintTool
)

@Composable
fun PaintApp(
    viewModel: WindowsDesktopViewModel,
    modifier: Modifier = Modifier
) {
    var currentTool by remember { mutableStateOf(PaintTool.PENCIL) }
    var selectedColor by remember { mutableStateOf(Color.Black) }
    var strokeWidth by remember { mutableStateOf(4f) }
    var strokes by remember { mutableStateOf(listOf<DrawnStroke>()) }
    var currentPoints by remember { mutableStateOf(listOf<Offset>()) }
    var showSavedMessage by remember { mutableStateOf(false) }

    val paletteColors = listOf(
        Color.Black, Color(0xFF7F7F7F), Color(0xFF880015), Color(0xFFED1C24),
        Color(0xFFFF7F27), Color(0xFFFFF200), Color(0xFF22B14C), Color(0xFF00A2E8),
        Color(0xFF3F48CC), Color(0xFFA349A4), Color.White, Color(0xFFC3C3C3),
        Color(0xFFB97A57), Color(0xFFFFAEC9), Color(0xFFFFC90E), Color(0xFFEFE4B0),
        Color(0xFFB5E61D), Color(0xFF99D9EA), Color(0xFF7092BE), Color(0xFFC8BFE7)
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF202028))
    ) {
        // MS Paint Ribbon
        Surface(
            color = Color(0xFF2B2B36),
            modifier = Modifier.fillMaxWidth().height(62.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Tools Section
                Column(
                    modifier = Modifier.padding(end = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        PaintToolIcon(Icons.Default.Edit, "Pencil", currentTool == PaintTool.PENCIL) {
                            currentTool = PaintTool.PENCIL
                            strokeWidth = 3f
                        }
                        PaintToolIcon(Icons.Default.Brush, "Brush", currentTool == PaintTool.BRUSH) {
                            currentTool = PaintTool.BRUSH
                            strokeWidth = 8f
                        }
                        PaintToolIcon(Icons.Default.AutoFixNormal, "Eraser", currentTool == PaintTool.ERASER) {
                            currentTool = PaintTool.ERASER
                            strokeWidth = 16f
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        PaintToolIcon(Icons.Default.CropLandscape, "Rect", currentTool == PaintTool.RECTANGLE) {
                            currentTool = PaintTool.RECTANGLE
                        }
                        PaintToolIcon(Icons.Default.RadioButtonUnchecked, "Circle", currentTool == PaintTool.CIRCLE) {
                            currentTool = PaintTool.CIRCLE
                        }
                        PaintToolIcon(Icons.Default.HorizontalRule, "Line", currentTool == PaintTool.LINE) {
                            currentTool = PaintTool.LINE
                        }
                    }
                }

                Divider(
                    color = Color(0xFF3E3E50),
                    modifier = Modifier.fillMaxHeight().width(1.dp).padding(vertical = 4.dp)
                )

                // Stroke Size Selector
                Column(
                    modifier = Modifier.padding(horizontal = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Size", color = Color.Gray, fontSize = 8.5.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        listOf(2f, 5f, 10f, 18f).forEach { size ->
                            Box(
                                modifier = Modifier
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .background(if (strokeWidth == size) Color(0xFF0078D7) else Color(0xFF383848))
                                    .clickable { strokeWidth = size },
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size((size * 0.6f).dp.coerceIn(2.dp, 10.dp))
                                        .clip(CircleShape)
                                        .background(Color.White)
                                )
                            }
                        }
                    }
                }

                Divider(
                    color = Color(0xFF3E3E50),
                    modifier = Modifier.fillMaxHeight().width(1.dp).padding(vertical = 4.dp)
                )

                // Color Palette Grid
                Column(
                    modifier = Modifier.padding(horizontal = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        paletteColors.take(10).forEach { color ->
                            Box(
                                modifier = Modifier
                                    .size(14.dp)
                                    .background(color)
                                    .border(1.dp, if (selectedColor == color) Color.White else Color.Black)
                                    .clickable {
                                        selectedColor = color
                                        if (currentTool == PaintTool.ERASER) currentTool = PaintTool.PENCIL
                                    }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        paletteColors.drop(10).take(10).forEach { color ->
                            Box(
                                modifier = Modifier
                                    .size(14.dp)
                                    .background(color)
                                    .border(1.dp, if (selectedColor == color) Color.White else Color.Black)
                                    .clickable {
                                        selectedColor = color
                                        if (currentTool == PaintTool.ERASER) currentTool = PaintTool.PENCIL
                                    }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                // Actions: Undo, Clear, Save
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(
                        onClick = { if (strokes.isNotEmpty()) strokes = strokes.dropLast(1) },
                        modifier = Modifier.size(26.dp)
                    ) {
                        Icon(Icons.Default.Undo, contentDescription = "Undo", tint = Color.LightGray, modifier = Modifier.size(16.dp))
                    }
                    IconButton(
                        onClick = { strokes = emptyList() },
                        modifier = Modifier.size(26.dp)
                    ) {
                        Icon(Icons.Default.DeleteSweep, contentDescription = "Clear", tint = Color.LightGray, modifier = Modifier.size(16.dp))
                    }
                    IconButton(
                        onClick = {
                            viewModel.saveTextFile("C:/Users/Administrator/Pictures", "Artwork_${System.currentTimeMillis() % 10000}.png", "PAINT_IMAGE_DATA")
                            showSavedMessage = true
                        },
                        modifier = Modifier.size(26.dp)
                    ) {
                        Icon(Icons.Default.Save, contentDescription = "Save", tint = Color(0xFF90CAF9), modifier = Modifier.size(16.dp))
                    }
                }
            }
        }

        // Canvas Area (Pure white drawing canvas)
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(6.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(Color.White)
                .pointerInput(currentTool, selectedColor, strokeWidth) {
                    detectDragGestures(
                        onDragStart = { offset ->
                            currentPoints = listOf(offset)
                        },
                        onDrag = { change, _ ->
                            change.consume()
                            currentPoints = currentPoints + change.position
                        },
                        onDragEnd = {
                            if (currentPoints.isNotEmpty()) {
                                val stroke = DrawnStroke(
                                    points = currentPoints,
                                    color = if (currentTool == PaintTool.ERASER) Color.White else selectedColor,
                                    strokeWidth = strokeWidth,
                                    tool = currentTool
                                )
                                strokes = strokes + stroke
                                currentPoints = emptyList()
                            }
                        },
                        onDragCancel = { currentPoints = emptyList() }
                    )
                }
                .testTag("paint_canvas")
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                // Render completed strokes
                strokes.forEach { stroke ->
                    when (stroke.tool) {
                        PaintTool.PENCIL, PaintTool.BRUSH, PaintTool.ERASER -> {
                            if (stroke.points.size > 1) {
                                val path = Path().apply {
                                    moveTo(stroke.points.first().x, stroke.points.first().y)
                                    for (i in 1 until stroke.points.size) {
                                        lineTo(stroke.points[i].x, stroke.points[i].y)
                                    }
                                }
                                drawPath(
                                    path = path,
                                    color = stroke.color,
                                    style = Stroke(
                                        width = stroke.strokeWidth,
                                        cap = StrokeCap.Round,
                                        join = StrokeJoin.Round
                                    )
                                )
                            } else if (stroke.points.isNotEmpty()) {
                                drawCircle(
                                    color = stroke.color,
                                    radius = stroke.strokeWidth / 2f,
                                    center = stroke.points.first()
                                )
                            }
                        }
                        PaintTool.RECTANGLE -> {
                            if (stroke.points.size > 1) {
                                val start = stroke.points.first()
                                val end = stroke.points.last()
                                val left = minOf(start.x, end.x)
                                val top = minOf(start.y, end.y)
                                val w = kotlin.math.abs(end.x - start.x)
                                val h = kotlin.math.abs(end.y - start.y)
                                drawRect(
                                    color = stroke.color,
                                    topLeft = Offset(left, top),
                                    size = Size(w, h),
                                    style = Stroke(width = stroke.strokeWidth)
                                )
                            }
                        }
                        PaintTool.CIRCLE -> {
                            if (stroke.points.size > 1) {
                                val start = stroke.points.first()
                                val end = stroke.points.last()
                                val center = Offset((start.x + end.x) / 2f, (start.y + end.y) / 2f)
                                val radius = (start - end).getDistance() / 2f
                                drawCircle(
                                    color = stroke.color,
                                    radius = radius,
                                    center = center,
                                    style = Stroke(width = stroke.strokeWidth)
                                )
                            }
                        }
                        PaintTool.LINE -> {
                            if (stroke.points.size > 1) {
                                drawLine(
                                    color = stroke.color,
                                    start = stroke.points.first(),
                                    end = stroke.points.last(),
                                    strokeWidth = stroke.strokeWidth,
                                    cap = StrokeCap.Round
                                )
                            }
                        }
                    }
                }

                // Render current active stroke preview
                if (currentPoints.isNotEmpty()) {
                    val activeColor = if (currentTool == PaintTool.ERASER) Color.White else selectedColor
                    when (currentTool) {
                        PaintTool.PENCIL, PaintTool.BRUSH, PaintTool.ERASER -> {
                            if (currentPoints.size > 1) {
                                val path = Path().apply {
                                    moveTo(currentPoints.first().x, currentPoints.first().y)
                                    for (i in 1 until currentPoints.size) {
                                        lineTo(currentPoints[i].x, currentPoints[i].y)
                                    }
                                }
                                drawPath(
                                    path = path,
                                    color = activeColor,
                                    style = Stroke(
                                        width = strokeWidth,
                                        cap = StrokeCap.Round,
                                        join = StrokeJoin.Round
                                    )
                                )
                            }
                        }
                        PaintTool.RECTANGLE -> {
                            val start = currentPoints.first()
                            val end = currentPoints.last()
                            val left = minOf(start.x, end.x)
                            val top = minOf(start.y, end.y)
                            val w = kotlin.math.abs(end.x - start.x)
                            val h = kotlin.math.abs(end.y - start.y)
                            drawRect(
                                color = activeColor,
                                topLeft = Offset(left, top),
                                size = Size(w, h),
                                style = Stroke(width = strokeWidth)
                            )
                        }
                        PaintTool.CIRCLE -> {
                            val start = currentPoints.first()
                            val end = currentPoints.last()
                            val center = Offset((start.x + end.x) / 2f, (start.y + end.y) / 2f)
                            val radius = (start - end).getDistance() / 2f
                            drawCircle(
                                color = activeColor,
                                radius = radius,
                                center = center,
                                style = Stroke(width = strokeWidth)
                            )
                        }
                        PaintTool.LINE -> {
                            drawLine(
                                color = activeColor,
                                start = currentPoints.first(),
                                end = currentPoints.last(),
                                strokeWidth = strokeWidth,
                                cap = StrokeCap.Round
                            )
                        }
                    }
                }
            }
        }

        // Status bar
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
                    text = if (showSavedMessage) "Saved to Pictures!" else "Tool: ${currentTool.name}",
                    color = if (showSavedMessage) Color(0xFF81C784) else Color.Gray,
                    fontSize = 9.sp
                )
                Text(text = "800 x 600px", color = Color.Gray, fontSize = 9.sp)
            }
        }
    }
}

@Composable
private fun PaintToolIcon(
    icon: ImageVector,
    title: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(24.dp)
            .clip(RoundedCornerShape(3.dp))
            .background(if (isSelected) Color(0xFF0078D7) else Color.Transparent)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = title, tint = Color.White, modifier = Modifier.size(15.dp))
    }
}
