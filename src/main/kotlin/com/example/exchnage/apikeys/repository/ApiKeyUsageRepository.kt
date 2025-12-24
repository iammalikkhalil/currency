package com.example.exchnage.apikeys.repository

import com.example.exchnage.apikeys.domain.ApiKey
import com.example.exchnage.apikeys.domain.ApiKeyUsage
import com.example.exchnage.apikeys.domain.ApiUsageWindow
import java.time.LocalDate
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param

interface ApiKeyUsageRepository : JpaRepository<ApiKeyUsage, Long> {
    fun findByApiKeyAndTimeWindowAndWindowStart(
        apiKey: ApiKey,
        timeWindow: ApiUsageWindow,
        windowStart: LocalDate
    ): ApiKeyUsage?

    fun findByTimeWindowAndWindowStart(
        timeWindow: ApiUsageWindow,
        windowStart: LocalDate
    ): List<ApiKeyUsage>

    @Query(
        """
        select coalesce(sum(u.requestCount), 0)
        from ApiKeyUsage u
        where u.timeWindow = :timeWindow and u.windowStart = :windowStart
        """
    )
    fun sumRequestCountByTimeWindowAndWindowStart(
        @Param("timeWindow") timeWindow: ApiUsageWindow,
        @Param("windowStart") windowStart: LocalDate
    ): Long
}
