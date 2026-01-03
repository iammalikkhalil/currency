package com.example.exchnage.data.datasource.local

import com.example.exchnage.domain.model.ApiKey
import com.example.exchnage.domain.model.ApiKeyStatus
import org.springframework.data.jpa.repository.JpaRepository

interface ApiKeyJpaRepository : JpaRepository<ApiKey, Long> {
    fun findByProviderNameIgnoreCaseAndStatus(providerName: String, status: ApiKeyStatus): List<ApiKey>
}
