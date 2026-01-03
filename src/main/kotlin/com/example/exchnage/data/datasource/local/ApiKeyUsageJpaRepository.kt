package com.example.exchnage.data.datasource.local

import com.example.exchnage.domain.model.ApiKey
import com.example.exchnage.domain.model.ApiKeyUsage
import com.example.exchnage.domain.model.ApiUsageWindow
import java.time.LocalDate
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param

interface ApiKeyUsageJpaRepository : JpaRepository<ApiKeyUsage, Long> {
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
