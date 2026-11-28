package com.example.musicdownloader

import com.example.musicdownloader.domain.usecase.ValidateUrlUseCase
import com.example.musicdownloader.domain.usecase.ValidationResult
import org.junit.Test
import org.junit.Assert.*

class ValidateUrlUseCaseTest {

    private val validateUrlUseCase = ValidateUrlUseCase()

    @Test
    fun `empty string returns invalid`() {
        val result = validateUrlUseCase("")
        assertTrue(result is ValidationResult.Invalid)
        assertEquals("Please enter a URL", (result as ValidationResult.Invalid).message)
    }

    @Test
    fun `whitespace only string returns invalid`() {
        val result = validateUrlUseCase("   ")
        assertTrue(result is ValidationResult.Invalid)
        assertEquals("Please enter a URL", (result as ValidationResult.Invalid).message)
    }

    @Test
    fun `valid https url returns valid`() {
        val result = validateUrlUseCase("https://example.com/audio.mp3")
        assertTrue(result is ValidationResult.Valid)
    }

    @Test
    fun `valid YouTube url returns valid`() {
        val result = validateUrlUseCase("https://youtube.com/watch?v=i-EXgX279wU")
        assertTrue(result is ValidationResult.Valid)
    }

    @Test
    fun `valid YouTube Music url with playlist returns valid`() {
        val result = validateUrlUseCase("https://music.youtube.com/watch?v=i-EXgX279wU&list=RDAMVMFIayg9beGeg")
        assertTrue(result is ValidationResult.Valid)
    }

    @Test
    fun `valid YouTube short url returns valid`() {
        val result = validateUrlUseCase("https://youtu.be/i-EXgX279wU")
        assertTrue(result is ValidationResult.Valid)
    }

    @Test
    fun `valid http url returns valid`() {
        val result = validateUrlUseCase("http://example.com/audio.mp3")
        assertTrue(result is ValidationResult.Valid)
    }

    @Test
    fun `missing scheme returns invalid`() {
        val result = validateUrlUseCase("example.com/audio.mp3")
        assertTrue(result is ValidationResult.Invalid)
    }

    @Test
    fun `unsupported scheme returns invalid`() {
        val result = validateUrlUseCase("file:///path/to/audio.mp3")
        assertTrue(result is ValidationResult.Invalid)
    }

    @Test
    fun `missing host returns invalid`() {
        val result = validateUrlUseCase("https:///audio.mp3")
        assertTrue(result is ValidationResult.Invalid)
    }

    @Test
    fun `malformed url returns invalid`() {
        val result = validateUrlUseCase("not a url at all")
        assertTrue(result is ValidationResult.Invalid)
    }

    @Test
    fun `valid url with path and query returns valid`() {
        val result = validateUrlUseCase("https://example.com/path/to/audio.mp3?token=abc")
        assertTrue(result is ValidationResult.Valid)
    }

    @Test
    fun `url with port returns valid`() {
        val result = validateUrlUseCase("https://example.com:8080/audio.mp3")
        assertTrue(result is ValidationResult.Valid)
    }

    @Test
    fun `ftp scheme returns invalid`() {
        val result = validateUrlUseCase("ftp://example.com/audio.mp3")
        assertTrue(result is ValidationResult.Invalid)
    }
}