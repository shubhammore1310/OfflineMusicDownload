package com.example.musicdownloader

import com.example.musicdownloader.domain.model.DownloadState
import com.example.musicdownloader.domain.usecase.ValidateUrlUseCase
import com.example.musicdownloader.domain.usecase.ValidationResult
import com.example.musicdownloader.viewmodel.HomeViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class HomeViewModelTest {

    private lateinit var viewModel: HomeViewModel

    @Before
    fun setUp() {
        viewModel = HomeViewModel(
            validateUrlUseCase = ValidateUrlUseCase(),
        )
    }

    @Test
    fun `initial state is idle`() {
        assertEquals("", viewModel.urlInput.value)
        assertEquals(null, viewModel.validationResult.value)
        assertEquals(DownloadState.Idle, viewModel.downloadState.value)
    }

    @Test
    fun `url change updates input and clears validation`() {
        viewModel.onUrlChanged("https://example.com/audio.mp3")
        assertEquals("https://example.com/audio.mp3", viewModel.urlInput.value)
        assertEquals(null, viewModel.validationResult.value)
    }

    @Test
    fun `check link with invalid url sets invalid result`() {
        viewModel.onUrlChanged("invalid url")
        viewModel.onCheckLink()
        assertTrue(viewModel.validationResult.value is ValidationResult.Invalid)
    }

    @Test
    fun `check link with valid url sets valid result`() {
        viewModel.onUrlChanged("https://example.com/audio.mp3")
        viewModel.onCheckLink()
        assertTrue(viewModel.validationResult.value is ValidationResult.Valid)
    }

    @Test
    fun `cancel download sets state to cancelled`() {
        viewModel.onCancelDownload()
        assertEquals(DownloadState.Cancelled, viewModel.downloadState.value)
    }

    @Test
    fun `reset download sets state to idle`() {
        viewModel.onCancelDownload()
        viewModel.onResetDownload()
        assertEquals(DownloadState.Idle, viewModel.downloadState.value)
    }
}
