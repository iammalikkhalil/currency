package com.example.exchnage.domain.repository

import com.example.exchnage.domain.model.ApiKey
import com.example.exchnage.domain.model.ApiKeyUsage
import com.example.exchnage.domain.model.ApiUsageWindow
import java.time.LocalDate

interface ApiKeyUsageRepository {
    fun findByApiKeyAndTimeWindowAndWindowStart(
        apiKey: ApiKey,
        timeWindow: ApiUsageWindow,
        windowStart: LocalDate
    ): ApiKeyUsage?

    fun findByTimeWindowAndWindowStart(
        timeWindow: ApiUsageWindow,
        windowStart: LocalDate
    ): List<ApiKeyUsage>

    fun sumRequestCountByTimeWindowAndWindowStart(
        timeWindow: ApiUsageWindow,
        windowStart: LocalDate
    ): Long

    fun save(usage: ApiKeyUsage): ApiKeyUsage

    fun count(): Long
}
