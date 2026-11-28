package com.example.musicdownloader.domain.model

sealed interface DownloadState {
    data object Idle : DownloadState
    data object Resolving : DownloadState
    data object FetchingMetadata : DownloadState
    data class MetadataFetched(
        val title: String,
        val duration: Long?,
        val thumbnailUrl: String?,
        val formats: List<AudioFormat>,
    ) : DownloadState
    data class Downloading(val bytesRead: Long, val totalBytes: Long?) : DownloadState
    data object Processing : DownloadState
    data class Completed(val mediaUri: String) : DownloadState
    data class Failed(val message: String, val canRetry: Boolean) : DownloadState
    data object Cancelled : DownloadState
}

sealed class AudioFormat {
    object ORIGINAL : AudioFormat()
    object MP3_320 : AudioFormat()
    object M4A : AudioFormat()

    override fun toString(): String {
        return when (this) {
            is ORIGINAL -> "Original (Best Available)"
            is MP3_320 -> "MP3 320 kbps"
            is M4A -> "M4A (AAC)"
        }
    }
}
