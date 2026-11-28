package com.example.musicdownloader.data.storage

import android.content.ContentValues
import android.content.Context
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import java.io.File
import java.io.IOException
import java.io.InputStream

object MediaStorageSaver {

    fun saveToMusicLibrary(
        context: Context,
        inputFile: File,
        filename: String,
        mimeType: String,
    ): Uri {
        val resolver = context.contentResolver
        val contentValues = ContentValues().apply {
            put(MediaStore.Audio.Media.DISPLAY_NAME, filename)
            put(MediaStore.Audio.Media.MIME_TYPE, mimeType)
            put(MediaStore.Audio.Media.TITLE, filename.substringBeforeLast('.').takeIf { it.isNotBlank() } ?: filename)
            put(MediaStore.Audio.Media.IS_MUSIC, 1)
            put(MediaStore.Audio.Media.RELATIVE_PATH, "${Environment.DIRECTORY_MUSIC}/")
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            contentValues.put(MediaStore.Audio.Media.IS_PENDING, 1)
        } else {
            // For Android 8-9, we still use RELATIVE_PATH but need to handle the file path
            // MediaStore will handle the path on these versions too
        }

        val uri = resolver.insert(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, contentValues)
            ?: throw IOException("Failed to create MediaStore record")

        try {
            resolver.openOutputStream(uri)?.use { outputStream ->
                inputFile.inputStream().use { inputStream ->
                    inputStream.copyTo(outputStream)
                }
            } ?: throw IOException("Failed to open output stream for MediaStore")

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val updateValues = ContentValues().apply {
                    put(MediaStore.Audio.Media.IS_PENDING, 0)
                }
                resolver.update(uri, updateValues, null, null)
            } else {
                // On Android 8-9, trigger media scanner
                MediaScannerConnection.scanFile(
                    context,
                    arrayOf(uri.toString()),
                    arrayOf(mimeType),
                    null,
                )
            }
            return uri
        } catch (e: Exception) {
            // Clean up the pending entry on failure
            resolver.delete(uri, null, null)
            throw e
        } finally {
            // Clean up temp file
            if (inputFile.exists()) {
                inputFile.delete()
            }
        }
    }
}