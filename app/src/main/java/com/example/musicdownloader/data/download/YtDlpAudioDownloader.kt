package com.example.musicdownloader.data.download

import android.content.Context
import android.net.Uri
import com.example.musicdownloader.data.storage.MediaStorageSaver
import com.example.musicdownloader.domain.model.AudioFormat
import com.example.musicdownloader.domain.model.DownloadState
import com.yausername.youtubedl_android.YoutubeDL
import com.yausername.youtubedl_android.YoutubeDLException
import com.yausername.youtubedl_android.YoutubeDLRequest
import com.yausername.youtubedl_android.mapper.VideoInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

class YtDlpAudioDownloader {

    private val youtubeDL: YoutubeDL
        get() = YoutubeDL.getInstance()

    suspend fun fetchVideoInfo(url: String): VideoInfo? = withContext(Dispatchers.IO) {
        try {
            youtubeDL.getInfo(url)
        } catch (e: Exception) {
            null
        }
    }

    fun download(
        context: Context,
        url: String,
        format: AudioFormat = AudioFormat.MP3_320,
    ): Flow<DownloadState> = callbackFlow {
        trySend(DownloadState.Resolving)

        val tempDir = File(context.cacheDir, "yt_dlp_temp_${UUID.randomUUID()}")
        if (!tempDir.exists()) {
            tempDir.mkdirs()
        }

        val processId = "dl_${System.currentTimeMillis()}"

        try {
            trySend(DownloadState.FetchingMetadata)
            var videoInfo: VideoInfo? = null
            try {
                videoInfo = youtubeDL.getInfo(url)
            } catch (_: Exception) {
                // Ignore if getInfo fails (e.g., direct download URL)
            }

            if (videoInfo != null) {
                val title = videoInfo.title ?: videoInfo.fulltitle ?: "Audio"
                val duration = videoInfo.duration.toLong()
                val thumbnailUrl = videoInfo.thumbnail

                trySend(
                    DownloadState.MetadataFetched(
                        title = title,
                        duration = duration,
                        thumbnailUrl = thumbnailUrl,
                        formats = listOf(AudioFormat.ORIGINAL, AudioFormat.MP3_320, AudioFormat.M4A),
                    ),
                )
            }

            trySend(DownloadState.Downloading(0, 100))

            val outputTemplate = File(tempDir, "%(title)s.%(ext)s").absolutePath
            val request = YoutubeDLRequest(url)

            request.addOption("-o", outputTemplate)
            request.addOption("--no-playlist")
            request.addOption("--no-warnings")

            when (format) {
                is AudioFormat.ORIGINAL -> {
                    request.addOption("-f", "bestaudio/best")
                }

                is AudioFormat.MP3_320 -> {
                    request.addOption("-f", "bestaudio/best")
                    request.addOption("--extract-audio")
                    request.addOption("--audio-format", "mp3")
                    request.addOption("--audio-quality", "0")
                }

                is AudioFormat.M4A -> {
                    request.addOption("-f", "bestaudio/best")
                    request.addOption("--extract-audio")
                    request.addOption("--audio-format", "m4a")
                    request.addOption("--audio-quality", "0")
                }
            }

            // Execute yt-dlp with progress callback
            youtubeDL.execute(request, processId) { progress: Float, _: Long, _: String ->
                val percent = progress.coerceIn(0f, 100f).toLong()
                trySend(DownloadState.Downloading(bytesRead = percent, totalBytes = 100L))
            }

            // Find the downloaded audio file
            val downloadedFile = tempDir.listFiles()?.firstOrNull { it.isFile && it.length() > 0 }
            if (downloadedFile == null || !downloadedFile.exists()) {
                trySend(DownloadState.Failed("Download completed but output file not found.", canRetry = true))
                close()
                return@callbackFlow
            }

            trySend(DownloadState.Processing)

            val mimeType = when (format) {
                is AudioFormat.MP3_320 -> "audio/mpeg"
                is AudioFormat.M4A -> "audio/mp4"
                is AudioFormat.ORIGINAL -> getMimeTypeFromExtension(downloadedFile.extension)
            }

            val filename = sanitizeFilename(downloadedFile.name)
            val mediaUri: Uri = MediaStorageSaver.saveToMusicLibrary(
                context = context,
                inputFile = downloadedFile,
                filename = filename,
                mimeType = mimeType,
            )

            // Cleanup temp directory
            tempDir.deleteRecursively()

            trySend(DownloadState.Completed(mediaUri.toString()))
            close()
        } catch (e: YoutubeDL.CanceledException) {
            tempDir.deleteRecursively()
            trySend(DownloadState.Cancelled)
            close()
        } catch (e: YoutubeDLException) {
            tempDir.deleteRecursively()
            trySend(DownloadState.Failed("yt-dlp error: ${e.message ?: "Extraction failed"}", canRetry = true))
            close()
        } catch (e: Exception) {
            tempDir.deleteRecursively()
            if (e is kotlinx.coroutines.CancellationException) {
                trySend(DownloadState.Cancelled)
            } else {
                trySend(DownloadState.Failed("Download failed: ${e.localizedMessage ?: e.message}", canRetry = true))
            }
            close()
        }

        awaitClose {
            try {
                youtubeDL.destroyProcessById(processId)
            } catch (_: Exception) {
            }
            tempDir.deleteRecursively()
        }
    }.flowOn(Dispatchers.IO)

    private fun sanitizeFilename(filename: String): String {
        return filename.replace(Regex("""[^a-zA-Z0-9._-]"""), "_")
            .replace(Regex("""_+"""), "_")
    }

    private fun getMimeTypeFromExtension(ext: String): String {
        return when (ext.lowercase()) {
            "mp3" -> "audio/mpeg"
            "m4a", "aac" -> "audio/mp4"
            "opus" -> "audio/opus"
            "ogg" -> "audio/ogg"
            "wav" -> "audio/wav"
            "flac" -> "audio/flac"
            else -> "audio/mpeg"
        }
    }
}
