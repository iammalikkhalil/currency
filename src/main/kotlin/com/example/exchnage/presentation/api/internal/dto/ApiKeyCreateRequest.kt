package com.example.exchnage.presentation.api.internal.dto

import com.example.exchnage.domain.model.ApiKeyStatus
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotBlank

data class ApiKeyCreateRequest(
    @field:NotBlank
    val providerName: String,
    @field:NotBlank
    val apiKey: String,
    @field:Min(0)
    val monthlyQuota: Int,
    val status: ApiKeyStatus? = null
)
