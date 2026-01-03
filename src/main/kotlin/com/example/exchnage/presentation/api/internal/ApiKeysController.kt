package com.example.exchnage.presentation.api.internal

import com.example.exchnage.domain.model.ApiKeyStatus
import com.example.exchnage.domain.usecase.CreateApiKeyUseCase
import com.example.exchnage.presentation.api.internal.dto.ApiKeyCreateRequest
import com.example.exchnage.presentation.api.internal.dto.ApiKeyResponse
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/internal/api-keys")
class ApiKeysController(
    private val createApiKeyUseCase: CreateApiKeyUseCase
) {
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun create(@Valid @RequestBody request: ApiKeyCreateRequest): ApiKeyResponse {
        val saved = createApiKeyUseCase.create(
            providerName = request.providerName,
            apiKey = request.apiKey,
            monthlyQuota = request.monthlyQuota,
            status = request.status ?: ApiKeyStatus.ACTIVE
        )
        return ApiKeyResponse(
            id = saved.id ?: 0,
            providerName = saved.providerName,
            status = saved.status.name,
            monthlyQuota = saved.monthlyQuota
        )
    }
}
