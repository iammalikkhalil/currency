package com.example.exchnage.domain.usecase

import com.example.exchnage.domain.model.ApiKey
import com.example.exchnage.domain.model.ApiKeyStatus
import com.example.exchnage.domain.repository.ApiKeyRepository
import org.springframework.stereotype.Service

@Service
class CreateApiKeyUseCase(
    private val apiKeyRepository: ApiKeyRepository
) {
    fun create(
        providerName: String,
        apiKey: String,
        monthlyQuota: Int,
        status: ApiKeyStatus
    ): ApiKey {
        val entity = ApiKey(
            providerName = providerName.trim(),
            apiKey = apiKey.trim(),
            monthlyQuota = monthlyQuota,
            status = status
        )
        return apiKeyRepository.save(entity)
    }
}
