package com.example.musicdownloader.viewmodel

import android.content.ContentUris
import android.content.Context
import android.provider.MediaStore
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class SavedAudioItem(
    val id: Long,
    val title: String,
    val displayName: String,
    val sizeBytes: Long,
    val durationMs: Long,
    val contentUri: String,
)

class LibraryViewModel : ViewModel() {

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    private val _songs = MutableStateFlow<List<SavedAudioItem>>(emptyList())
    val songs = _songs.asStateFlow()

    fun loadSongs(context: Context) {
        viewModelScope.launch(Dispatchers.IO) {
            _isLoading.value = true
            val items = mutableListOf<SavedAudioItem>()
            val resolver = context.applicationContext.contentResolver

            val projection = arrayOf(
                MediaStore.Audio.Media._ID,
                MediaStore.Audio.Media.TITLE,
                MediaStore.Audio.Media.DISPLAY_NAME,
                MediaStore.Audio.Media.SIZE,
                MediaStore.Audio.Media.DURATION,
            )

            val sortOrder = "${MediaStore.Audio.Media.DATE_ADDED} DESC"

            try {
                resolver.query(
                    MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                    projection,
                    "${MediaStore.Audio.Media.IS_MUSIC} != 0",
                    null,
                    sortOrder,
                )?.use { cursor ->
                    val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
                    val titleColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
                    val displayNameColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DISPLAY_NAME)
                    val sizeColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.SIZE)
                    val durationColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)

                    while (cursor.moveToNext()) {
                        val id = cursor.getLong(idColumn)
                        val rawTitle = cursor.getString(titleColumn)
                        val displayName = cursor.getString(displayNameColumn)
                        val size = cursor.getLong(sizeColumn)
                        val duration = cursor.getLong(durationColumn)

                        val title = if (!rawTitle.isNullOrBlank()) rawTitle else (displayName ?: "Unknown Audio")
                        val uri = ContentUris.withAppendedId(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, id)

                        items.add(
                            SavedAudioItem(
                                id = id,
                                title = title,
                                displayName = displayName ?: "Unknown",
                                sizeBytes = size,
                                durationMs = duration,
                                contentUri = uri.toString(),
                            ),
                        )
                    }
                }
            } catch (_: Exception) {
                // Ignore query exceptions gracefully
            }

            _songs.value = items
            _isLoading.value = false
        }
    }
}