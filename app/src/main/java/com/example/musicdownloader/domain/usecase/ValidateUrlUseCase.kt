package com.example.musicdownloader.domain.usecase

import java.net.URL

sealed interface ValidationResult {
    data object Valid : ValidationResult
    data class Invalid(val message: String) : ValidationResult
}

class ValidateUrlUseCase {
    operator fun invoke(input: String): ValidationResult {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) {
            return ValidationResult.Invalid("Please enter a URL")
        }

        return try {
            val url = URL(trimmed)
            val protocol = url.protocol.lowercase()
            if (protocol !in setOf("http", "https")) {
                ValidationResult.Invalid("Only HTTP and HTTPS URLs are supported")
            } else if (url.host.isNullOrEmpty()) {
                ValidationResult.Invalid("URL must have a valid host")
            } else {
                ValidationResult.Valid
            }
        } catch (e: Exception) {
            ValidationResult.Invalid("Please enter a valid HTTP or HTTPS URL")
        }
    }
}