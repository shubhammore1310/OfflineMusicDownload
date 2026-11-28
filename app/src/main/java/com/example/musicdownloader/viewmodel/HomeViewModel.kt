package com.example.musicdownloader.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.musicdownloader.data.download.AudioDownloader
import com.example.musicdownloader.data.download.YtDlpAudioDownloader
import com.example.musicdownloader.domain.model.AudioFormat
import com.example.musicdownloader.domain.model.DownloadState
import com.example.musicdownloader.domain.usecase.ValidateUrlUseCase
import com.example.musicdownloader.domain.usecase.ValidationResult
import com.yausername.youtubedl_android.mapper.VideoInfo
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HomeViewModel(
    private val validateUrlUseCase: ValidateUrlUseCase = ValidateUrlUseCase(),
    private val audioDownloader: AudioDownloader = AudioDownloader(),
    private val ytDlpAudioDownloader: YtDlpAudioDownloader = YtDlpAudioDownloader(),
) : ViewModel() {

    private val _urlInput = MutableStateFlow("")
    val urlInput = _urlInput.asStateFlow()

    private val _validationResult = MutableStateFlow<ValidationResult?>(null)
    val validationResult = _validationResult.asStateFlow()

    private val _downloadState = MutableStateFlow<DownloadState>(DownloadState.Idle)
    val downloadState = _downloadState.asStateFlow()

    private val _selectedFormat = MutableStateFlow<AudioFormat>(AudioFormat.MP3_320)
    val selectedFormat = _selectedFormat.asStateFlow()

    private val _availableFormats = MutableStateFlow<List<AudioFormat>>(emptyList())
    val availableFormats = _availableFormats.asStateFlow()

    private val _videoTitle = MutableStateFlow<String>("")
    val videoTitle = _videoTitle.asStateFlow()

    private val _videoThumbnail = MutableStateFlow<String?>(null)
    val videoThumbnail = _videoThumbnail.asStateFlow()

    private val _isPlatformUrl = MutableStateFlow(false)
    val isPlatformUrl = _isPlatformUrl.asStateFlow()

    private var downloadJob: Job? = null

    fun onUrlChanged(newUrl: String) {
        _urlInput.value = newUrl
        _validationResult.value = null
        _availableFormats.value = emptyList()
        _videoTitle.value = ""
        _videoThumbnail.value = null
        _isPlatformUrl.value = isPlatformUrl(newUrl)
        if (_downloadState.value is DownloadState.Failed || _downloadState.value is DownloadState.Completed) {
            _downloadState.value = DownloadState.Idle
        }
    }

    fun onCheckLink() {
        val result = validateUrlUseCase(_urlInput.value)
        _validationResult.value = result

        // If it's a platform URL, fetch metadata
        if (result is ValidationResult.Valid && isPlatformUrl(_urlInput.value)) {
            fetchMetadata(_urlInput.value)
        }
    }

    private fun fetchMetadata(url: String) {
        viewModelScope.launch {
            try {
                val videoInfo: VideoInfo? = ytDlpAudioDownloader.fetchVideoInfo(url)
                if (videoInfo != null) {
                    _videoTitle.value = videoInfo.title ?: videoInfo.fulltitle ?: ""
                    _videoThumbnail.value = videoInfo.thumbnail
                    _availableFormats.value = listOf(AudioFormat.ORIGINAL, AudioFormat.MP3_320, AudioFormat.M4A)
                }
            } catch (e: Exception) {
                // Ignore metadata fetch errors
            }
        }
    }

    fun onFormatSelected(format: AudioFormat) {
        _selectedFormat.value = format
    }

    fun onStartDownload(context: Context) {
        val result = validateUrlUseCase(_urlInput.value)
        _validationResult.value = result

        if (result is ValidationResult.Invalid) {
            return
        }

        downloadJob?.cancel()
        downloadJob = viewModelScope.launch {
            val url = _urlInput.value
            val format = _selectedFormat.value
            val isPlatform = isPlatformUrl(url)

            val downloadFlow = if (isPlatform) {
                ytDlpAudioDownloader.download(context.applicationContext, url, format)
            } else {
                audioDownloader.download(context.applicationContext, url)
            }

            downloadFlow.collect { state ->
                _downloadState.value = state
                if (state is DownloadState.MetadataFetched) {
                    _videoTitle.value = state.title
                    _videoThumbnail.value = state.thumbnailUrl
                    _availableFormats.value = state.formats
                }
            }
        }
    }

    fun onCancelDownload() {
        downloadJob?.cancel()
        downloadJob = null
        _downloadState.value = DownloadState.Cancelled
    }

    fun onResetDownload() {
        downloadJob?.cancel()
        downloadJob = null
        _downloadState.value = DownloadState.Idle
        _availableFormats.value = emptyList()
        _videoTitle.value = ""
        _videoThumbnail.value = null
    }

    fun clearValidation() {
        _validationResult.value = null
    }

    private fun isPlatformUrl(url: String): Boolean {
        val lowerUrl = url.lowercase()
        return lowerUrl.contains("youtube.com") ||
            lowerUrl.contains("youtu.be") ||
            lowerUrl.contains("vimeo.com") ||
            lowerUrl.contains("soundcloud.com") ||
            lowerUrl.contains("bandcamp.com") ||
            lowerUrl.contains("twitch.tv") ||
            lowerUrl.contains("tiktok.com") ||
            lowerUrl.contains("instagram.com") ||
            lowerUrl.contains("facebook.com") ||
            lowerUrl.contains("fb.watch") ||
            lowerUrl.contains("twitter.com") ||
            lowerUrl.contains("x.com")
    }

    override fun onCleared() {
        super.onCleared()
        downloadJob?.cancel()
    }
}
