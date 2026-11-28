package com.example.musicdownloader

import android.app.Application
import android.util.Log
import com.yausername.aria2c.Aria2c
import com.yausername.ffmpeg.FFmpeg
import com.yausername.youtubedl_android.YoutubeDL
import com.yausername.youtubedl_android.YoutubeDLException

class MusicDownloaderApp : Application() {
    companion object {
        @Suppress("UNUSED_PROPERTY")
        @JvmStatic
        var instance: MusicDownloaderApp? = null
            private set
    }

    override fun onCreate() {
        super.onCreate()
        instance = this
        initializeYtDlp()
    }

    private fun initializeYtDlp() {
        try {
            YoutubeDL.getInstance().init(this)
            FFmpeg.getInstance().init(this)
            Aria2c.getInstance().init(this)
            Log.i("MusicDownloaderApp", "youtubedl-android initialized successfully")
        } catch (e: YoutubeDLException) {
            Log.e("MusicDownloaderApp", "Failed to initialize youtubedl-android", e)
        }
    }

    fun updateYtDlp(channel: YoutubeDL.UpdateChannel = YoutubeDL.UpdateChannel.STABLE) {
        try {
            YoutubeDL.getInstance().updateYoutubeDL(this, channel)
        } catch (e: YoutubeDLException) {
            Log.e("MusicDownloaderApp", "Failed to update yt-dlp", e)
        }
    }
}
