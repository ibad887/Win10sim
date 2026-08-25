package com.example.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CursorType
import com.example.model.WindowDisplayState
import com.example.model.WindowItem
import com.example.viewmodel.WindowsDesktopViewModel
import kotlin.math.roundToInt

@Composable
fun WindowFrame(
    window: WindowItem,
    isFocused: Boolean,
    viewModel: WindowsDesktopViewModel,
    accentColor: Color,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    if (window.displayState == WindowDisplayState.MINIMIZED) return

    val isMaximized = window.displayState == WindowDisplayState.MAXIMIZED

    val windowModifier = if (isMaximized) {
        Modifier
            .fillMaxSize()
            .padding(bottom = 46.dp) // Taskbar height
    } else {
        Modifier
            .offset { IntOffset(window.x.roundToInt(), window.y.roundToInt()) }
            .size(window.width.dp, window.height.dp)
    }

    Box(
        modifier = modifier
            .then(windowModifier)
            .pointerInput(window.id) {
                detectTapGestures {
                    viewModel.focusWindow(window.id)
                }
            }
            .shadow(if (isFocused) 12.dp else 4.dp, RoundedCornerShape(if (isMaximized) 0.dp else 4.dp))
            .clip(RoundedCornerShape(if (isMaximized) 0.dp else 4.dp))
            .background(Color(0xFF1E1E24))
            .border(
                1.dp,
                if (isFocused) accentColor else Color(0xFF383848),
                RoundedCornerShape(if (isMaximized) 0.dp else 4.dp)
            )
            .testTag("window_${window.id}")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Title Bar
            Surface(
                color = if (isFocused) Color(0xFF252530) else Color(0xFF181820),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(32.dp)
                    .pointerInput(window.id) {
                        detectTapGestures(
                            onTap = { viewModel.focusWindow(window.id) },
                            onDoubleTap = { viewModel.toggleMaximizeWindow(window.id) }
                        )
                    }
                    .pointerInput(window.id) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            viewModel.focusWindow(window.id)
                            viewModel.updateWindowPosition(window.id, dragAmount.x, dragAmount.y)
                        }
                    }
                    .testTag("titlebar_${window.id}")
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // App icon & Title
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AppIconVisual(appType = window.appType, size = 16.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = window.title,
                            color = if (isFocused) Color.White else Color.Gray,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1
                        )
                    }

                    // Window Control Buttons (Minimize, Maximize, Close)
                    Row(
                        modifier = Modifier.fillMaxHeight(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Minimize Button
                        WindowControlButton(
                            onClick = { viewModel.minimizeWindow(window.id) },
                            hoverColor = Color.White.copy(alpha = 0.15f),
                            testTag = "btn_minimize_${window.id}"
                        ) {
                            Text(
                                text = "—",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Maximize / Restore Button
                        WindowControlButton(
                            onClick = { viewModel.toggleMaximizeWindow(window.id) },
                            hoverColor = Color.White.copy(alpha = 0.15f),
                            testTag = "btn_maximize_${window.id}"
                        ) {
                            Text(
                                text = if (isMaximized) "❐" else "□",
                                color = Color.White,
                                fontSize = 11.sp
                            )
                        }

                        // Close Button (Red on hover/click)
                        WindowControlButton(
                            onClick = { viewModel.closeWindow(window.id) },
                            hoverColor = Color(0xFFE81123),
                            testTag = "btn_close_${window.id}"
                        ) {
                            Text(
                                text = "✕",
                                color = Color.White,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }

            // Window Content Area
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(Color(0xFF202028))
            ) {
                content()
            }
        }

        // Resizing Handles (only active when not maximized)
        if (!isMaximized) {
            // Right edge resize
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .width(8.dp)
                    .fillMaxHeight()
                    .pointerInput(window.id) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            viewModel.updateWindowSize(window.id, dragAmount.x, 0f)
                        }
                    }
            )

            // Bottom edge resize
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .height(8.dp)
                    .fillMaxWidth()
                    .pointerInput(window.id) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            viewModel.updateWindowSize(window.id, 0f, dragAmount.y)
                        }
                    }
            )

            // Bottom-Right corner resize
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(16.dp)
                    .pointerInput(window.id) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            viewModel.updateWindowSize(window.id, dragAmount.x, dragAmount.y)
                        }
                    }
            )
        }
    }
}

@Composable
private fun WindowControlButton(
    onClick: () -> Unit,
    hoverColor: Color,
    testTag: String,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxHeight()
            .width(36.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = hoverColor)
            ) { onClick() }
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}
