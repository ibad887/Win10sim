package com.example.model

enum class FileType {
    FOLDER,
    TEXT,
    IMAGE,
    AUDIO,
    SYSTEM,
    SHORTCUT
}

data class VirtualFile(
    val id: String,
    val name: String,
    val path: String, // e.g. "C:/Users/Administrator/Documents"
    val isDirectory: Boolean,
    val type: FileType,
    val content: String = "", // text content or image reference
    val sizeBytes: Long = 1024,
    val modifiedDate: String = "2026-08-21 10:30 AM"
)
