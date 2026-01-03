package com.example.exchnage.data.repository

import com.example.exchnage.data.datasource.local.ApiKeyUsageJpaRepository
import com.example.exchnage.domain.model.ApiKey
import com.example.exchnage.domain.model.ApiKeyUsage
import com.example.exchnage.domain.model.ApiUsageWindow
import com.example.exchnage.domain.repository.ApiKeyUsageRepository
import java.time.LocalDate
import org.springframework.stereotype.Repository

@Repository
class ApiKeyUsageRepositoryImpl(
    private val apiKeyUsageJpaRepository: ApiKeyUsageJpaRepository
) : ApiKeyUsageRepository {
    override fun findByApiKeyAndTimeWindowAndWindowStart(
        apiKey: ApiKey,
        timeWindow: ApiUsageWindow,
        windowStart: LocalDate
    ): ApiKeyUsage? {
        return apiKeyUsageJpaRepository
            .findByApiKeyAndTimeWindowAndWindowStart(apiKey, timeWindow, windowStart)
    }

    override fun findByTimeWindowAndWindowStart(
        timeWindow: ApiUsageWindow,
        windowStart: LocalDate
    ): List<ApiKeyUsage> {
        return apiKeyUsageJpaRepository.findByTimeWindowAndWindowStart(timeWindow, windowStart)
    }

    override fun sumRequestCountByTimeWindowAndWindowStart(
        timeWindow: ApiUsageWindow,
        windowStart: LocalDate
    ): Long {
        return apiKeyUsageJpaRepository.sumRequestCountByTimeWindowAndWindowStart(timeWindow, windowStart)
    }

    override fun save(usage: ApiKeyUsage): ApiKeyUsage = apiKeyUsageJpaRepository.save(usage)

    override fun count(): Long = apiKeyUsageJpaRepository.count()
}
