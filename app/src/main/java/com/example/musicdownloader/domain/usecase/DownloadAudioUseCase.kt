package com.example.musicdownloader.domain.usecase

import android.content.Context
import com.example.musicdownloader.data.download.AudioDownloader
import com.example.musicdownloader.domain.model.DownloadState
import kotlinx.coroutines.flow.Flow

class DownloadAudioUseCase(
    private val audioDownloader: AudioDownloader = AudioDownloader(),
) {
    operator fun invoke(context: Context, url: String): Flow<DownloadState> {
        return audioDownloader.download(context, url)
    }
}
