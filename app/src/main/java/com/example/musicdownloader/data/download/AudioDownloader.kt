package com.example.musicdownloader.data.download

import android.content.Context
import android.net.Uri
import android.webkit.MimeTypeMap
import com.example.musicdownloader.data.storage.MediaStorageSaver
import com.example.musicdownloader.domain.model.DownloadState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.isActive
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.net.URL
import java.util.concurrent.TimeUnit

class AudioDownloader(
    private val okHttpClient: OkHttpClient = defaultClient(),
) {
    companion object {
        private fun defaultClient(): OkHttpClient {
            return OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .followRedirects(true)
                .followSslRedirects(true)
                .build()
        }
    }

    fun download(context: Context, urlString: String): Flow<DownloadState> = flow {
        emit(DownloadState.Resolving)

        val tempFile = try {
            File.createTempFile("audio_dl_", ".tmp", context.cacheDir)
        } catch (e: Exception) {
            emit(DownloadState.Failed("Could not create temporary file: ${e.message}", canRetry = true))
            return@flow
        }

        try {
            val request = Request.Builder()
                .url(urlString)
                .header("User-Agent", "MusicDownloader/1.0 (Android)")
                .build()

            okHttpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    emit(DownloadState.Failed("Server error (HTTP ${response.code})", canRetry = true))
                    tempFile.delete()
                    return@flow
                }

                val body = response.body
                if (body == null) {
                    emit(DownloadState.Failed("Empty response body from server", canRetry = true))
                    tempFile.delete()
                    return@flow
                }

                val contentTypeHeader = response.header("Content-Type") ?: "audio/mpeg"
                val mimeType = sanitizeMimeType(contentTypeHeader)
                val totalBytes = if (body.contentLength() > 0) body.contentLength() else null
                val contentDisposition = response.header("Content-Disposition")
                val filename = determineFilename(urlString, contentDisposition, mimeType)

                // Validate that the content type indicates audio
                if (!isAudioContentType(mimeType)) {
                    // Check if it might be an HTML error page
                    val peekStream = body.byteStream()
                    val buffer = ByteArray(512)
                    val bytesPeeked = peekStream.read(buffer)
                    peekStream.close()
                    if (bytesPeeked > 0) {
                        val peekString = String(buffer, 0, bytesPeeked)
                        if (isHtmlOrErrorContent(peekString)) {
                            emit(DownloadState.Failed("Received HTML/error page instead of audio (HTTP ${response.code}). The URL may not be a direct audio link.", canRetry = false))
                            tempFile.delete()
                            return@flow
                        }
                    }
                }

                val inputStream = body.byteStream()
                val outputStream = FileOutputStream(tempFile)
                val buffer = ByteArray(8192)
                var bytesReadTotal = 0L
                var lastEmittedBytes = -1L

                try {
                    var bytesRead: Int
                    while (inputStream.read(buffer).also { bytesRead = it } != -1) {
                        if (!currentCoroutineContext().isActive) {
                            outputStream.close()
                            inputStream.close()
                            tempFile.delete()
                            emit(DownloadState.Cancelled)
                            return@flow
                        }
                        outputStream.write(buffer, 0, bytesRead)
                        bytesReadTotal += bytesRead

                        // Throttle progress updates: emit every 64KB or when total reached
                        if (bytesReadTotal - lastEmittedBytes >= 65536 || (totalBytes != null && bytesReadTotal == totalBytes)) {
                            lastEmittedBytes = bytesReadTotal
                            emit(DownloadState.Downloading(bytesReadTotal, totalBytes))
                        }
                    }
                    outputStream.flush()
                } finally {
                    outputStream.close()
                    inputStream.close()
                }

                // Validate downloaded file size
                if (bytesReadTotal == 0L) {
                    emit(DownloadState.Failed("Download completed but file is empty (0 bytes). The URL may not be a valid audio source.", canRetry = false))
                    tempFile.delete()
                    return@flow
                }

                // Check for suspiciously small files (likely error pages)
                if (bytesReadTotal < 10240) { // Less than 10KB
                    // Peek at the file to check if it's HTML/JSON error
                    val fileContent = tempFile.readText()
                    if (isHtmlOrErrorContent(fileContent)) {
                        emit(DownloadState.Failed("Downloaded file appears to be an error page (${bytesReadTotal} bytes), not audio. The URL may not be a direct audio link.", canRetry = false))
                        tempFile.delete()
                        return@flow
                    }
                }

                emit(DownloadState.Processing)

                val mediaUri: Uri = MediaStorageSaver.saveToMusicLibrary(
                    context = context,
                    inputFile = tempFile,
                    filename = filename,
                    mimeType = mimeType,
                )

                emit(DownloadState.Completed(mediaUri.toString()))
            }
        } catch (e: Exception) {
            if (tempFile.exists()) {
                tempFile.delete()
            }
            if (e is kotlinx.coroutines.CancellationException) {
                emit(DownloadState.Cancelled)
            } else {
                emit(DownloadState.Failed("Download failed: ${e.localizedMessage ?: e.message}", canRetry = true))
            }
        }
    }.flowOn(Dispatchers.IO)

    private fun sanitizeMimeType(contentTypeHeader: String): String {
        val rawMime = contentTypeHeader.split(";").firstOrNull()?.trim() ?: "audio/mpeg"
        return if (rawMime.startsWith("audio/") || rawMime == "application/octet-stream") {
            rawMime
        } else {
            "audio/mpeg"
        }
    }

    private fun isAudioContentType(mimeType: String): Boolean {
        return mimeType.startsWith("audio/") || mimeType == "application/octet-stream"
    }

    private fun isHtmlOrErrorContent(content: String): Boolean {
        val lowerContent = content.trim().lowercase()
        // Check for HTML
        if (lowerContent.startsWith("<!doctype html") ||
            lowerContent.startsWith("<html") ||
            lowerContent.startsWith("<head") ||
            lowerContent.startsWith("<body") ||
            lowerContent.contains("<title>") ||
            lowerContent.contains("<script") ||
            lowerContent.contains("<div")) {
            return true
        }
        // Check for common JSON error responses
        if (lowerContent.startsWith("{") && (lowerContent.contains("error") || lowerContent.contains("message") || lowerContent.contains("status"))) {
            return true
        }
        // Check for XML error responses
        if (lowerContent.startsWith("<?xml") && (lowerContent.contains("error") || lowerContent.contains("<error>"))) {
            return true
        }
        return false
    }

    private fun determineFilename(
        urlString: String,
        contentDisposition: String?,
        mimeType: String,
    ): String {
        var nameFromHeader: String? = null
        if (!contentDisposition.isNullOrEmpty()) {
            val filenameMatch = Regex("""filename\*?=.*?['"]?([^'";\n]+)['"]?""", RegexOption.IGNORE_CASE)
                .find(contentDisposition)
            if (filenameMatch != null) {
                nameFromHeader = filenameMatch.groupValues[1].trim()
            }
        }

        var candidate = nameFromHeader
        if (candidate.isNullOrEmpty()) {
            candidate = try {
                val path = URL(urlString).path
                path.substringAfterLast('/').takeIf { it.isNotBlank() }
            } catch (_: Exception) {
                null
            }
        }

        if (candidate.isNullOrEmpty()) {
            candidate = "audio_${System.currentTimeMillis()}"
        }

        // Sanitize name
        var sanitized = candidate.replace(Regex("""[^a-zA-Z0-9._-]"""), "_")
            .replace(Regex("""_+"""), "_")

        // Ensure extension matches mimeType if missing or invalid
        val extFromMime = MimeTypeMap.getSingleton().getExtensionFromMimeType(mimeType) ?: "mp3"
        if (!sanitized.contains('.')) {
            sanitized = "$sanitized.$extFromMime"
        }

        return sanitized
    }
}