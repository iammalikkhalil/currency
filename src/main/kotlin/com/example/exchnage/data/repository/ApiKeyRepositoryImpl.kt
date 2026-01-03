package com.example.exchnage.data.repository

import com.example.exchnage.data.datasource.local.ApiKeyJpaRepository
import com.example.exchnage.domain.model.ApiKey
import com.example.exchnage.domain.model.ApiKeyStatus
import com.example.exchnage.domain.repository.ApiKeyRepository
import org.springframework.stereotype.Repository

@Repository
class ApiKeyRepositoryImpl(
    private val apiKeyJpaRepository: ApiKeyJpaRepository
) : ApiKeyRepository {
    override fun findByProviderNameIgnoreCaseAndStatus(
        providerName: String,
        status: ApiKeyStatus
    ): List<ApiKey> {
        return apiKeyJpaRepository.findByProviderNameIgnoreCaseAndStatus(providerName, status)
    }

    override fun findAll(): List<ApiKey> = apiKeyJpaRepository.findAll()

    override fun count(): Long = apiKeyJpaRepository.count()

    override fun save(apiKey: ApiKey): ApiKey = apiKeyJpaRepository.save(apiKey)
}
