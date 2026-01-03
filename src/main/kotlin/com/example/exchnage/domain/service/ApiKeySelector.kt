package com.example.exchnage.domain.service

import com.example.exchnage.domain.model.ApiKey
import com.example.exchnage.domain.model.ApiKeyStatus
import com.example.exchnage.domain.model.ApiUsageWindow
import com.example.exchnage.domain.repository.ApiKeyRepository
import com.example.exchnage.domain.repository.ApiKeyUsageRepository
import com.example.exchnage.domain.exception.KeyExhaustedException
import com.example.exchnage.infrastructure.config.ApiKeysProperties
import java.time.LocalDate
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service

@Service
class ApiKeySelector(
    private val apiKeyRepository: ApiKeyRepository,
    private val apiKeyUsageRepository: ApiKeyUsageRepository,
    private val properties: ApiKeysProperties
) {
    private val logger = LoggerFactory.getLogger(ApiKeySelector::class.java)

    fun selectKeyOrNullIfNone(
        providerName: String,
        window: ApiUsageWindow,
        windowStart: LocalDate
    ): ApiKey? {
        logger.info("Loading active API keys for {}", providerName)
        val activeKeys = apiKeyRepository.findByProviderNameIgnoreCaseAndStatus(
            providerName,
            ApiKeyStatus.ACTIVE
        )

        if (activeKeys.isEmpty()) {
            logger.warn("No active API keys found")
            return null
        }

        if (!properties.rotation.enabled) {
            return activeKeys.first()
        }

        return when (properties.rotation.strategy.lowercase()) {
            "usage-aware" -> selectUsageAware(activeKeys, window, windowStart)
            "random" -> activeKeys.shuffled().first()
            "first" -> activeKeys.first()
            else -> {
                logger.warn("Unknown rotation strategy {}, using usage-aware", properties.rotation.strategy)
                selectUsageAware(activeKeys, window, windowStart)
            }
        }
    }

    private fun selectUsageAware(
        activeKeys: List<ApiKey>,
        window: ApiUsageWindow,
        windowStart: LocalDate
    ): ApiKey {
        val scored = activeKeys.map { key ->
            val usage = apiKeyUsageRepository
                .findByApiKeyAndTimeWindowAndWindowStart(key, window, windowStart)
                ?.requestCount ?: 0

            val percent = if (key.monthlyQuota <= 0) {
                100
            } else {
                ((usage * 100.0) / key.monthlyQuota).toInt()
            }

            logger.info("Key {} usage: {} ({}%)", key.id, usage, percent)
            KeyScore(key, usage, percent)
        }

        val belowHard = scored.filter { it.usagePercent < properties.rotation.hardLimitPercent }
        if (belowHard.isEmpty()) {
            throw KeyExhaustedException("All API keys exhausted")
        }

        val belowSoft = belowHard.filter { it.usagePercent < properties.rotation.softLimitPercent }
        val pool = if (belowSoft.isNotEmpty()) belowSoft else belowHard

        val selected = pool.minBy { it.usageCount }.apiKey
        logger.info("Selected API key {}", selected.id)
        return selected
    }

    private data class KeyScore(
        val apiKey: ApiKey,
        val usageCount: Long,
        val usagePercent: Int
    )
}
