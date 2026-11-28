package com.example.musicdownloader.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class SettingsViewModel : ViewModel() {

    // TODO: Implement settings persistence with DataStore in future milestones
    private val _preferredFormat = MutableStateFlow("MP3, 320 kbps (when conversion is needed)")
    val preferredFormat = _preferredFormat.asStateFlow()
}