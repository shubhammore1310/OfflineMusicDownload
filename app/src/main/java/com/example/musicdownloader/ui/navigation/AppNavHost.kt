package com.example.musicdownloader.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Settings
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.musicdownloader.R
import com.example.musicdownloader.ui.screens.HomeScreen
import com.example.musicdownloader.ui.screens.LibraryScreen
import com.example.musicdownloader.ui.screens.SettingsScreen
import com.example.musicdownloader.viewmodel.MainViewModel
import com.example.musicdownloader.viewmodel.NavigationDestination
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun AppNavHost(
    modifier: Modifier,
    viewModel: MainViewModel,
) {
    val currentDestination = viewModel.currentDestination.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier,
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surfaceContainer,
            ) {
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Home, contentDescription = stringResource(R.string.accessibility_navigation_home)) },
                    label = { Text(stringResource(R.string.navigation_home), fontSize = 12.sp) },
                    selected = currentDestination.value == NavigationDestination.Home,
                    onClick = { viewModel.navigateTo(NavigationDestination.Home) },
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.LibraryMusic, contentDescription = stringResource(R.string.accessibility_navigation_library)) },
                    label = { Text(stringResource(R.string.navigation_library), fontSize = 12.sp) },
                    selected = currentDestination.value == NavigationDestination.Library,
                    onClick = { viewModel.navigateTo(NavigationDestination.Library) },
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Settings, contentDescription = stringResource(R.string.accessibility_navigation_settings)) },
                    label = { Text(stringResource(R.string.navigation_settings), fontSize = 12.sp) },
                    selected = currentDestination.value == NavigationDestination.Settings,
                    onClick = { viewModel.navigateTo(NavigationDestination.Settings) },
                )
            }
        },
        content = { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                when (currentDestination.value) {
                    NavigationDestination.Home -> HomeScreen()
                    NavigationDestination.Library -> LibraryScreen()
                    NavigationDestination.Settings -> SettingsScreen()
                }
            }
        },
    )
}