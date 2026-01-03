package com.example.exchnage.domain.service

import com.example.exchnage.domain.model.ApiKey
import com.example.exchnage.domain.model.ApiKeyUsage
import com.example.exchnage.domain.model.ApiUsageWindow
import com.example.exchnage.domain.repository.ApiKeyUsageRepository
import com.example.exchnage.infrastructure.config.ApiKeysProperties
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service

@Service
class ApiKeyUsageTracker(
    private val apiKeyUsageRepository: ApiKeyUsageRepository,
    private val properties: ApiKeysProperties
) {
    private val logger = LoggerFactory.getLogger(ApiKeyUsageTracker::class.java)

    fun recordUsage(apiKey: ApiKey) {
        if (!properties.usageTracking.enabled) {
            logger.info("⏭️ Usage tracking disabled")
            return
        }

        val window = resolveWindow()
        val windowStart = currentWindowStart(window)
        val now = Instant.now()

        val usage = apiKeyUsageRepository
            .findByApiKeyAndTimeWindowAndWindowStart(apiKey, window, windowStart)
            ?: ApiKeyUsage(
                apiKey = apiKey,
                timeWindow = window,
                windowStart = windowStart,
                requestCount = 0,
                lastUsedAt = now
            )

        usage.requestCount += 1
        usage.lastUsedAt = now

        logger.info(
            "🧮 Usage recorded for key {} window {} start {} count {}",
            apiKey.id,
            window,
            windowStart,
            usage.requestCount
        )
        apiKeyUsageRepository.save(usage)
    }

    fun resolveWindow(): ApiUsageWindow {
        return if (properties.usageTracking.window.equals("daily", ignoreCase = true)) {
            ApiUsageWindow.DAILY
        } else {
            ApiUsageWindow.MONTHLY
        }
    }

    fun currentWindowStart(window: ApiUsageWindow): LocalDate {
        val todayUtc = LocalDate.now(ZoneOffset.UTC)
        return when (window) {
            ApiUsageWindow.DAILY -> todayUtc
            ApiUsageWindow.MONTHLY -> todayUtc.withDayOfMonth(1)
        }
    }
}
