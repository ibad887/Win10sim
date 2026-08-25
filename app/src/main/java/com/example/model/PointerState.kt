package com.example.model

enum class CursorType {
    ARROW,
    POINTER_HAND,
    IBEAM,
    MOVE,
    RESIZE_HORIZONTAL,
    RESIZE_VERTICAL,
    RESIZE_DIAGONAL_1,
    RESIZE_DIAGONAL_2,
    BUSY
}

enum class TrackpadPosition {
    BOTTOM_RIGHT,
    BOTTOM_LEFT,
    BOTTOM_CENTER,
    FLOATING,
    FULLSCREEN_OVERLAY,
    MINIMIZED
}

data class PointerState(
    val x: Float = 400f,
    val y: Float = 300f,
    val cursorType: CursorType = CursorType.ARROW,
    val isLeftPressed: Boolean = false,
    val isRightPressed: Boolean = false,
    val isDragLocked: Boolean = false,
    val sensitivity: Float = 1.2f,
    val trackpadPosition: TrackpadPosition = TrackpadPosition.BOTTOM_RIGHT,
    val trackpadScale: Float = 1.0f,
    val trackpadAlpha: Float = 0.85f,
    val showVirtualTrackpad: Boolean = true,
    val hapticFeedbackEnabled: Boolean = true
)
