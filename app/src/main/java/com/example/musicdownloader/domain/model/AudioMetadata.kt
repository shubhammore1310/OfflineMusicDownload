package com.example.musicdownloader.domain.model

data class AudioMetadata(
    val title: String,
    val mimeType: String,
    val fileSizeBytes: Long?,
    val sourceName: String,
)