package com.example.exchnage.presentation.api.internal

import com.example.exchnage.presentation.api.internal.dto.ApiError
import com.example.exchnage.presentation.api.internal.dto.ApiErrorResponse
import com.example.exchnage.domain.exception.ExternalApiException
import com.example.exchnage.domain.exception.KeyExhaustedException
import com.example.exchnage.domain.exception.NoRatesFoundException
import java.util.UUID
import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice
class ApiExceptionHandler {
    private val logger = LoggerFactory.getLogger(ApiExceptionHandler::class.java)

    @ExceptionHandler(NoRatesFoundException::class)
    fun handleNotFound(ex: NoRatesFoundException): ResponseEntity<ApiErrorResponse> {
        logger.warn("📭 {}", ex.message)
        return buildError(HttpStatus.NOT_FOUND, "NO_RATES", ex.message ?: "No rates found")
    }

    @ExceptionHandler(IllegalArgumentException::class)
    fun handleBadRequest(ex: IllegalArgumentException): ResponseEntity<ApiErrorResponse> {
        logger.warn("🧯 {}", ex.message)
        return buildError(HttpStatus.BAD_REQUEST, "BAD_REQUEST", ex.message ?: "Bad request")
    }

    @ExceptionHandler(ExternalApiException::class)
    fun handleExternal(ex: ExternalApiException): ResponseEntity<ApiErrorResponse> {
        logger.warn("🌐 {}", ex.message)
        return buildError(HttpStatus.BAD_GATEWAY, "PROVIDER_ERROR", ex.message ?: "Provider error")
    }

    @ExceptionHandler(KeyExhaustedException::class)
    fun handleKeyExhausted(ex: KeyExhaustedException): ResponseEntity<ApiErrorResponse> {
        logger.warn("🔒 {}", ex.message)
        return buildError(HttpStatus.SERVICE_UNAVAILABLE, "KEY_EXHAUSTED", ex.message ?: "No available API keys")
    }

    @ExceptionHandler(Exception::class)
    fun handleUnexpected(ex: Exception): ResponseEntity<ApiErrorResponse> {
        logger.error("💥 Unexpected error", ex)
        return buildError(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR", "Unexpected error")
    }

    private fun buildError(
        status: HttpStatus,
        code: String,
        message: String
    ): ResponseEntity<ApiErrorResponse> {
        val response = ApiErrorResponse(
            requestId = UUID.randomUUID().toString(),
            error = ApiError(code = code, message = message)
        )
        return ResponseEntity.status(status).body(response)
    }
}
