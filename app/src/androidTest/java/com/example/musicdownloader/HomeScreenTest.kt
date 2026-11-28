package com.example.musicdownloader

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import org.junit.Rule
import org.junit.Test

class HomeScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun homeScreen_rendersTitleAndInput() {
        composeTestRule.setContent {
            com.example.musicdownloader.ui.theme.MusicDownloaderTheme {
                com.example.musicdownloader.ui.screens.HomeScreen()
            }
        }

        composeTestRule
            .onNodeWithText("Music Downloader")
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("Your music, made simple")
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("Download audio")
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("Check link")
            .assertIsDisplayed()
    }

    @Test
    fun homeScreen_invalidUrlShowsValidationMessage() {
        composeTestRule.setContent {
            com.example.musicdownloader.ui.theme.MusicDownloaderTheme {
                com.example.musicdownloader.ui.screens.HomeScreen()
            }
        }

        // Enter invalid URL
        composeTestRule
            .onNodeWithText("https://example.com/audio.mp3")
            .performTextInput("not a valid url")

        // Click check link
        composeTestRule
            .onNodeWithText("Check link")
            .performClick()

        // Should show validation error
        composeTestRule
            .onNodeWithText("Please enter a valid HTTP or HTTPS URL")
            .assertIsDisplayed()
    }

    @Test
    fun homeScreen_emptyUrlShowsValidationMessage() {
        composeTestRule.setContent {
            com.example.musicdownloader.ui.theme.MusicDownloaderTheme {
                com.example.musicdownloader.ui.screens.HomeScreen()
            }
        }

        // Click check link without entering anything
        composeTestRule
            .onNodeWithText("Check link")
            .performClick()

        // Should show validation error
        composeTestRule
            .onNodeWithText("Please enter a URL")
            .assertIsDisplayed()
    }

    @Test
    fun homeScreen_downloadButton_invalidUrlShowsValidationMessage() {
        composeTestRule.setContent {
            com.example.musicdownloader.ui.theme.MusicDownloaderTheme {
                com.example.musicdownloader.ui.screens.HomeScreen()
            }
        }

        // Enter invalid URL
        composeTestRule
            .onNodeWithText("https://example.com/audio.mp3")
            .performTextInput("invalid-link")

        // Click download audio
        composeTestRule
            .onNodeWithText("Download audio")
            .performClick()

        // Should show validation error
        composeTestRule
            .onNodeWithText("Please enter a valid HTTP or HTTPS URL")
            .assertIsDisplayed()
    }

    @Test
    fun homeScreen_validYouTubeUrlShowsValidMessage() {
        composeTestRule.setContent {
            com.example.musicdownloader.ui.theme.MusicDownloaderTheme {
                com.example.musicdownloader.ui.screens.HomeScreen()
            }
        }

        // Enter YouTube link
        composeTestRule
            .onNodeWithText("https://example.com/audio.mp3")
            .performTextInput("https://youtube.com/watch?v=i-EXgX279wU")

        // Click check link
        composeTestRule
            .onNodeWithText("Check link")
            .performClick()

        // Should show valid format message
        composeTestRule
            .onNodeWithText("Valid URL format")
            .assertIsDisplayed()
    }

    @Test
    fun homeScreen_validYouTubeMusicUrlShowsValidMessage() {
        composeTestRule.setContent {
            com.example.musicdownloader.ui.theme.MusicDownloaderTheme {
                com.example.musicdownloader.ui.screens.HomeScreen()
            }
        }

        // Enter YouTube Music link
        composeTestRule
            .onNodeWithText("https://example.com/audio.mp3")
            .performTextInput("https://music.youtube.com/watch?v=i-EXgX279wU&list=RDAMVMFIayg9beGeg")

        // Click check link
        composeTestRule
            .onNodeWithText("Check link")
            .performClick()

        // Should show valid format message
        composeTestRule
            .onNodeWithText("Valid URL format")
            .assertIsDisplayed()
    }
}
