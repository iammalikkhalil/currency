package com.example.exchnage.apikeys.repository

import com.example.exchnage.apikeys.domain.ApiKey
import com.example.exchnage.apikeys.domain.ApiKeyStatus
import org.springframework.data.jpa.repository.JpaRepository

interface ApiKeyRepository : JpaRepository<ApiKey, Long> {
    fun findByProviderNameIgnoreCaseAndStatus(providerName: String, status: ApiKeyStatus): List<ApiKey>
}
