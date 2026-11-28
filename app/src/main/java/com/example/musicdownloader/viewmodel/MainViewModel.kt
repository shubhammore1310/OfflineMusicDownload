package com.example.musicdownloader.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

sealed interface NavigationDestination {
    data object Home : NavigationDestination
    data object Library : NavigationDestination
    data object Settings : NavigationDestination
}

class MainViewModel : ViewModel() {

    private val _currentDestination = MutableStateFlow<NavigationDestination>(NavigationDestination.Home)
    val currentDestination = _currentDestination.asStateFlow()

    fun navigateTo(destination: NavigationDestination) {
        _currentDestination.value = destination
    }
}