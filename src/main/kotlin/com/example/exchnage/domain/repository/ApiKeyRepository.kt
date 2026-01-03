package com.example.exchnage.domain.repository

import com.example.exchnage.domain.model.ApiKey
import com.example.exchnage.domain.model.ApiKeyStatus

interface ApiKeyRepository {
    fun findByProviderNameIgnoreCaseAndStatus(
        providerName: String,
        status: ApiKeyStatus
    ): List<ApiKey>

    fun findAll(): List<ApiKey>

    fun count(): Long

    fun save(apiKey: ApiKey): ApiKey
}
