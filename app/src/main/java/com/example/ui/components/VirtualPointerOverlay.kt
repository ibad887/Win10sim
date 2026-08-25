package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CursorType
import com.example.model.PointerState
import com.example.model.TrackpadPosition
import com.example.viewmodel.WindowsDesktopViewModel
import kotlin.math.roundToInt

@Composable
fun VirtualPointerRenderer(
    pointerState: PointerState,
    modifier: Modifier = Modifier
) {
    // Draw the active Windows 10 cursor icon at (pointerState.x, pointerState.y)
    Box(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(Unit) { /* Let clicks pass through unless on trackpad */ }
    ) {
        Canvas(
            modifier = Modifier
                .offset { IntOffset(pointerState.x.roundToInt(), pointerState.y.roundToInt()) }
                .size(32.dp)
        ) {
            when (pointerState.cursorType) {
                CursorType.ARROW -> drawWindowsArrowCursor(pointerState.isLeftPressed || pointerState.isDragLocked)
                CursorType.POINTER_HAND -> drawWindowsHandCursor()
                CursorType.IBEAM -> drawWindowsIBeamCursor()
                CursorType.MOVE -> drawWindowsMoveCursor()
                CursorType.RESIZE_HORIZONTAL -> drawWindowsResizeHCursor()
                CursorType.RESIZE_VERTICAL -> drawWindowsResizeVCursor()
                CursorType.RESIZE_DIAGONAL_1, CursorType.RESIZE_DIAGONAL_2 -> drawWindowsResizeDiagCursor()
                CursorType.BUSY -> drawWindowsBusyCursor()
            }
        }
    }
}

private fun DrawScope.drawWindowsArrowCursor(isPressed: Boolean) {
    val scale = size.width / 24f
    val path = Path().apply {
        moveTo(0f * scale, 0f * scale)
        lineTo(0f * scale, 17f * scale)
        lineTo(4.5f * scale, 13.5f * scale)
        lineTo(8f * scale, 21f * scale)
        lineTo(11f * scale, 19.5f * scale)
        lineTo(7.5f * scale, 12f * scale)
        lineTo(13f * scale, 12f * scale)
        close()
    }

    // Shadow
    drawPath(
        path = path,
        color = Color.Black.copy(alpha = 0.35f),
        style = Fill
    )
    // White body
    val bodyColor = if (isPressed) Color(0xFFE0E0E0) else Color.White
    drawPath(
        path = path,
        color = bodyColor,
        style = Fill
    )
    // Crisp dark border
    drawPath(
        path = path,
        color = Color(0xFF1E1E1E),
        style = Stroke(width = 1.6f * scale, cap = StrokeCap.Round, join = StrokeJoin.Miter)
    )
}

private fun DrawScope.drawWindowsHandCursor() {
    val scale = size.width / 24f
    val path = Path().apply {
        moveTo(8f * scale, 1f * scale)
        lineTo(8f * scale, 9f * scale)
        lineTo(6f * scale, 9f * scale)
        lineTo(3f * scale, 11f * scale)
        lineTo(3f * scale, 14f * scale)
        lineTo(8f * scale, 20f * scale)
        lineTo(17f * scale, 20f * scale)
        lineTo(19f * scale, 15f * scale)
        lineTo(19f * scale, 9f * scale)
        lineTo(17f * scale, 9f * scale)
        lineTo(17f * scale, 7f * scale)
        lineTo(15f * scale, 7f * scale)
        lineTo(15f * scale, 6f * scale)
        lineTo(13f * scale, 6f * scale)
        lineTo(13f * scale, 1f * scale)
        close()
    }
    drawPath(path = path, color = Color.White, style = Fill)
    drawPath(path = path, color = Color(0xFF1E1E1E), style = Stroke(width = 1.6f * scale))
}

private fun DrawScope.drawWindowsIBeamCursor() {
    val midX = size.width / 2f
    val h = size.height
    drawLine(Color.White, Offset(midX - 6f, 2f), Offset(midX + 6f, 2f), strokeWidth = 3f)
    drawLine(Color.Black, Offset(midX - 6f, 2f), Offset(midX + 6f, 2f), strokeWidth = 1.5f)
    drawLine(Color.White, Offset(midX, 2f), Offset(midX, h - 2f), strokeWidth = 3f)
    drawLine(Color.Black, Offset(midX, 2f), Offset(midX, h - 2f), strokeWidth = 1.5f)
    drawLine(Color.White, Offset(midX - 6f, h - 2f), Offset(midX + 6f, h - 2f), strokeWidth = 3f)
    drawLine(Color.Black, Offset(midX - 6f, h - 2f), Offset(midX + 6f, h - 2f), strokeWidth = 1.5f)
}

private fun DrawScope.drawWindowsMoveCursor() {
    val center = Offset(size.width / 2f, size.height / 2f)
    drawCircle(Color.Black, radius = 10f, center = center, style = Stroke(width = 2f))
    drawCircle(Color.White, radius = 9f, center = center, style = Fill)
    drawLine(Color.Black, Offset(center.x - 12f, center.y), Offset(center.x + 12f, center.y), strokeWidth = 2f)
    drawLine(Color.Black, Offset(center.x, center.y - 12f), Offset(center.x, center.y + 12f), strokeWidth = 2f)
}

private fun DrawScope.drawWindowsResizeHCursor() {
    val midY = size.height / 2f
    val w = size.width
    drawLine(Color.Black, Offset(2f, midY), Offset(w - 2f, midY), strokeWidth = 3f)
    drawLine(Color.White, Offset(2f, midY), Offset(w - 2f, midY), strokeWidth = 1.5f)
}

private fun DrawScope.drawWindowsResizeVCursor() {
    val midX = size.width / 2f
    val h = size.height
    drawLine(Color.Black, Offset(midX, 2f), Offset(midX, h - 2f), strokeWidth = 3f)
    drawLine(Color.White, Offset(midX, 2f), Offset(midX, h - 2f), strokeWidth = 1.5f)
}

private fun DrawScope.drawWindowsResizeDiagCursor() {
    drawLine(Color.Black, Offset(3f, 3f), Offset(size.width - 3f, size.height - 3f), strokeWidth = 3f)
    drawLine(Color.White, Offset(3f, 3f), Offset(size.width - 3f, size.height - 3f), strokeWidth = 1.5f)
}

private fun DrawScope.drawWindowsBusyCursor() {
    val center = Offset(size.width / 2f, size.height / 2f)
    drawCircle(
        color = Color(0xFF0078D7),
        radius = 8f,
        center = center,
        style = Stroke(width = 3f, cap = StrokeCap.Round)
    )
}

@Composable
fun VirtualTrackpadController(
    viewModel: WindowsDesktopViewModel,
    pointerState: PointerState,
    onLeftClick: (Float, Float) -> Unit,
    onRightClick: (Float, Float) -> Unit,
    onDoubleClick: (Float, Float) -> Unit,
    onScroll: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    var isExpanded by remember { mutableStateOf(true) }
    var isTouchingSurface by remember { mutableStateOf(false) }

    val trackpadAlignment = when (pointerState.trackpadPosition) {
        TrackpadPosition.BOTTOM_LEFT -> Alignment.BottomStart
        TrackpadPosition.BOTTOM_CENTER -> Alignment.BottomCenter
        TrackpadPosition.BOTTOM_RIGHT -> Alignment.BottomEnd
        TrackpadPosition.FLOATING -> Alignment.BottomEnd
        TrackpadPosition.FULLSCREEN_OVERLAY -> Alignment.Center
        TrackpadPosition.MINIMIZED -> Alignment.BottomEnd
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(bottom = 54.dp, start = 12.dp, end = 12.dp),
        contentAlignment = trackpadAlignment
    ) {
        if (!pointerState.showVirtualTrackpad) {
            // Minimized Floating Button
            FloatingActionButton(
                onClick = { viewModel.toggleVirtualTrackpad() },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("show_trackpad_fab")
            ) {
                Icon(Icons.Default.Mouse, contentDescription = "Show Virtual Trackpad")
            }
        } else {
            // Authentic Laptop-style Trackpad Card ("Professional Polish")
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color(0xFF2A2A2A).copy(alpha = pointerState.trackpadAlpha),
                tonalElevation = 8.dp,
                shadowElevation = 14.dp,
                modifier = Modifier
                    .width(260.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(18.dp))
                    .shadow(12.dp, RoundedCornerShape(18.dp), ambientColor = Color.Black, spotColor = Color.Black)
                    .testTag("virtual_trackpad_card")
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    // Trackpad Header ("Professional Polish")
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "TOUCHPAD CONTROLLER",
                                color = Color(0xFF9E9E9E),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            // Sensitivity switch
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.08f))
                                    .clickable {
                                        val nextSens = when {
                                            pointerState.sensitivity < 1.0f -> 1.2f
                                            pointerState.sensitivity < 1.8f -> 2.0f
                                            else -> 0.8f
                                        }
                                        viewModel.setPointerSensitivity(nextSens)
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${pointerState.sensitivity}x",
                                    color = Color(0xFF90CAF9),
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            // Cycle position (Left / Center / Right)
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.08f))
                                    .clickable {
                                        val nextPos = when (pointerState.trackpadPosition) {
                                            TrackpadPosition.BOTTOM_RIGHT -> TrackpadPosition.BOTTOM_LEFT
                                            TrackpadPosition.BOTTOM_LEFT -> TrackpadPosition.BOTTOM_CENTER
                                            else -> TrackpadPosition.BOTTOM_RIGHT
                                        }
                                        viewModel.setTrackpadPosition(nextPos)
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.SwapHoriz,
                                    contentDescription = "Move Trackpad",
                                    tint = Color.White.copy(alpha = 0.75f),
                                    modifier = Modifier.size(15.dp)
                                )
                            }

                            // Minimize
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.08f))
                                    .clickable { viewModel.toggleVirtualTrackpad() },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = "Hide Trackpad",
                                    tint = Color.White.copy(alpha = 0.75f),
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Trackpad Main Area & Side Scroll Wheel
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(118.dp)
                    ) {
                        // Touch Surface (Relative displacement & Tap detection)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (isTouchingSurface) Color.Black.copy(alpha = 0.6f) else Color.Black.copy(alpha = 0.40f)
                                )
                                .border(
                                    1.dp,
                                    if (pointerState.isDragLocked) Color(0xFF0078D7) else Color.White.copy(alpha = 0.10f),
                                    RoundedCornerShape(14.dp)
                                )
                                .pointerInput(Unit) {
                                    detectTapGestures(
                                        onTap = {
                                            onLeftClick(pointerState.x, pointerState.y)
                                        },
                                        onDoubleTap = {
                                            onDoubleClick(pointerState.x, pointerState.y)
                                        },
                                        onLongPress = {
                                            onRightClick(pointerState.x, pointerState.y)
                                        }
                                    )
                                }
                                .pointerInput(Unit) {
                                    detectDragGestures(
                                        onDragStart = { isTouchingSurface = true },
                                        onDragEnd = { isTouchingSurface = false },
                                        onDragCancel = { isTouchingSurface = false },
                                        onDrag = { change, dragAmount ->
                                            change.consume()
                                            viewModel.movePointerDelta(dragAmount.x, dragAmount.y)
                                        }
                                    )
                                }
                                .testTag("trackpad_touch_surface"),
                            contentAlignment = Alignment.Center
                        ) {
                            // Subtle dashed outline inner guide
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(8.dp)
                                    .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(10.dp))
                            )

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    Icons.Default.TouchApp,
                                    contentDescription = null,
                                    tint = if (pointerState.isDragLocked) Color(0xFF0078D7) else Color.White.copy(alpha = 0.25f),
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = if (pointerState.isDragLocked) "DRAG LOCKED" else "SLIDE TO MOVE POINTER",
                                    color = if (pointerState.isDragLocked) Color(0xFF90CAF9) else Color(0xFF757575),
                                    fontSize = 8.5.sp,
                                    letterSpacing = 1.2.sp,
                                    fontWeight = if (pointerState.isDragLocked) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(6.dp))

                        // Scroll Bar strip on side of trackpad
                        Box(
                            modifier = Modifier
                                .width(28.dp)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.Black.copy(alpha = 0.35f))
                                .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
                                .pointerInput(Unit) {
                                    detectDragGestures { change, dragAmount ->
                                        change.consume()
                                        onScroll(dragAmount.y)
                                    }
                                }
                                .testTag("trackpad_scroll_strip"),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .padding(vertical = 4.dp)
                            ) {
                                Icon(
                                    Icons.Default.KeyboardArrowUp,
                                    contentDescription = "Scroll Up",
                                    tint = Color.White.copy(alpha = 0.6f),
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "↕",
                                    color = Color(0xFF0078D7),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Icon(
                                    Icons.Default.KeyboardArrowDown,
                                    contentDescription = "Scroll Down",
                                    tint = Color.White.copy(alpha = 0.6f),
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Physical-style Mouse Buttons: [ LMB ] [ DRAG ] [ 2x TAP ] [ RMB ]
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        // Left Mouse Button
                        Button(
                            onClick = { onLeftClick(pointerState.x, pointerState.y) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White.copy(alpha = 0.08f),
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(8.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp),
                            modifier = Modifier
                                .weight(1.2f)
                                .height(38.dp)
                                .testTag("trackpad_lmb_button")
                        ) {
                            Text("LMB", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        // Drag Lock Button
                        Button(
                            onClick = { viewModel.toggleDragLock() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (pointerState.isDragLocked) Color(0xFF0078D7) else Color.White.copy(alpha = 0.05f),
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(8.dp),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (pointerState.isDragLocked) Color(0xFF0078D7) else Color.White.copy(alpha = 0.08f)
                            ),
                            contentPadding = PaddingValues(horizontal = 2.dp, vertical = 6.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(38.dp)
                                .testTag("trackpad_drag_lock_button")
                        ) {
                            Text(
                                if (pointerState.isDragLocked) "HOLD" else "DRAG",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        // Double Click Button
                        Button(
                            onClick = { onDoubleClick(pointerState.x, pointerState.y) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White.copy(alpha = 0.05f),
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(8.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
                            contentPadding = PaddingValues(horizontal = 2.dp, vertical = 6.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(38.dp)
                                .testTag("trackpad_double_click_button")
                        ) {
                            Text("2x TAP", fontSize = 9.5.sp, fontWeight = FontWeight.SemiBold)
                        }

                        // Right Mouse Button
                        Button(
                            onClick = { onRightClick(pointerState.x, pointerState.y) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White.copy(alpha = 0.08f),
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(8.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp),
                            modifier = Modifier
                                .weight(1.2f)
                                .height(38.dp)
                                .testTag("trackpad_rmb_button")
                        ) {
                            Text("RMB", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun VirtualPointerOverlay(
    viewModel: WindowsDesktopViewModel,
    pointerState: PointerState,
    onLeftClick: (Float, Float) -> Unit = { _, _ -> },
    onRightClick: (Float, Float) -> Unit = { _, _ -> },
    onDoubleClick: (Float, Float) -> Unit = { _, _ -> },
    onScroll: (Float) -> Unit = {},
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        // Trackpad Controller
        VirtualTrackpadController(
            viewModel = viewModel,
            pointerState = pointerState,
            onLeftClick = onLeftClick,
            onRightClick = onRightClick,
            onDoubleClick = onDoubleClick,
            onScroll = onScroll
        )

        // Mouse Pointer Cursor Rendering
        VirtualPointerRenderer(pointerState = pointerState)
    }
}

