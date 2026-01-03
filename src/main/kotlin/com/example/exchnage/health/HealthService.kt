package com.example.exchnage.health

import com.example.exchnage.apikeys.repository.ApiKeyRepository
import com.example.exchnage.apikeys.repository.ApiKeyUsageRepository
import com.example.exchnage.apikeys.service.ApiKeyUsageTracker
import com.example.exchnage.config.DegradedModeProperties
import com.example.exchnage.config.ExchangeFetchProperties
import com.example.exchnage.config.HealthcheckProperties
import com.example.exchnage.health.dto.HealthcheckResponse
import com.example.exchnage.provider.fx.config.FxProviderProperties
import com.example.exchnage.rates.repository.LatestRateRepository
import com.example.exchnage.rates.repository.RateHistoryRepository
import com.example.exchnage.rates.service.FetchStateTracker
import java.time.Duration
import java.time.Instant
import java.time.ZoneOffset
import java.util.UUID
import org.slf4j.LoggerFactory
import org.springframework.core.env.Environment
import org.springframework.stereotype.Service

@Service
class HealthService(
    private val latestRateRepository: LatestRateRepository,
    private val rateHistoryRepository: RateHistoryRepository,
    private val apiKeyRepository: ApiKeyRepository,
    private val degradedModeProperties: DegradedModeProperties,
    private val healthcheckProperties: HealthcheckProperties,
    private val apiKeyUsageTracker: ApiKeyUsageTracker,
    private val apiKeyUsageRepository: ApiKeyUsageRepository,
    private val fetchStateTracker: FetchStateTracker,
    private val exchangeFetchProperties: ExchangeFetchProperties,
    private val fxProviderProperties: FxProviderProperties,
    private val environment: Environment
) {
    private val logger = LoggerFactory.getLogger(HealthService::class.java)
    private val startedAt = Instant.now()

    fun getStatus(): HealthcheckResponse {
        val now = Instant.now()
        logger.info("Healthcheck requested")
        val latestRate = latestRateRepository.findTopByOrderByFetchedAtDesc()
        val lastFetchAt = latestRate?.fetchedAt ?: fetchStateTracker.getLastFetchAt()

        val dataAgeMinutes = lastFetchAt?.let {
            Duration.between(it, now).toMinutes()
        }

        val stale = if (degradedModeProperties.enabled && dataAgeMinutes != null) {
            dataAgeMinutes >= degradedModeProperties.maxStaleHours * 60
        } else {
            null
        }

        val window = apiKeyUsageTracker.resolveWindow()
        val windowStart = apiKeyUsageTracker.currentWindowStart(window)

        val totalRequests = apiKeyUsageRepository
            .sumRequestCountByTimeWindowAndWindowStart(window, windowStart)

        val usageEntries = apiKeyUsageRepository.findByTimeWindowAndWindowStart(window, windowStart)
            .associateBy { it.apiKey?.id }

        val apiKeys = apiKeyRepository.findAll()
        val keyUsageInfo = apiKeys.map { key ->
            val usage = usageEntries[key.id]
            val requestCount = usage?.requestCount ?: 0
            val usagePercent = if (key.monthlyQuota <= 0) {
                null
            } else {
                ((requestCount * 100.0) / key.monthlyQuota).toInt()
            }
            HealthcheckResponse.ApiKeyUsageInfo(
                id = key.id ?: 0,
                providerName = key.providerName,
                status = key.status.name,
                monthlyQuota = key.monthlyQuota,
                requestCount = requestCount,
                usagePercent = usagePercent,
                lastUsedAt = usage?.lastUsedAt
            )
        }

        val activeKeyId = if (healthcheckProperties.showActiveKey) {
            fetchStateTracker.getLastApiKeyId()
        } else {
            null
        }
        val lastError = fetchStateTracker.getLastErrorMessage()
        val lastErrorAt = fetchStateTracker.getLastErrorAt()

        logger.info(
            "Health: lastFetchAt={}, dataAgeMinutes={}, stale={}, activeKeyId={}, totalRequests={}, lastError={}",
            lastFetchAt,
            dataAgeMinutes,
            stale,
            activeKeyId,
            totalRequests,
            lastError
        )

        val uptimeSeconds = Duration.between(startedAt, now).seconds
        val profiles = environment.activeProfiles.toList()

        val apiUsageInfo = if (healthcheckProperties.showApiUsage) {
            HealthcheckResponse.ApiUsageInfo(
                window = window.name.lowercase(),
                windowStart = windowStart.atStartOfDay().atOffset(ZoneOffset.UTC).toString(),
                totalRequests = totalRequests,
                keys = keyUsageInfo
            )
        } else {
            HealthcheckResponse.ApiUsageInfo(
                window = "disabled",
                windowStart = "",
                totalRequests = 0,
                keys = emptyList()
            )
        }

        return HealthcheckResponse(
            status = "UP",
            requestId = UUID.randomUUID().toString(),
            time = now,
            app = HealthcheckResponse.AppInfo(
                startedAt = startedAt,
                uptimeSeconds = uptimeSeconds,
                activeProfiles = profiles
            ),
            scheduler = HealthcheckResponse.SchedulerInfo(
                enabled = exchangeFetchProperties.enabled,
                frequency = exchangeFetchProperties.frequency,
                jitterMinutes = HealthcheckResponse.JitterRange(
                    min = exchangeFetchProperties.jitterMinutes.min,
                    max = exchangeFetchProperties.jitterMinutes.max
                ),
                jitterSeconds = HealthcheckResponse.JitterRange(
                    min = exchangeFetchProperties.jitterSeconds.min,
                    max = exchangeFetchProperties.jitterSeconds.max
                )
            ),
            provider = HealthcheckResponse.ProviderInfo(
                name = fxProviderProperties.name,
                baseUrl = fxProviderProperties.baseUrl,
                latestEndpoint = fxProviderProperties.endpoints.latest,
                timeoutSeconds = fxProviderProperties.timeoutSeconds
            ),
            fetch = HealthcheckResponse.FetchInfo(
                lastFetchAt = lastFetchAt,
                lastSnapshotId = fetchStateTracker.getLastSnapshotId(),
                lastApiKeyId = activeKeyId,
                dataAgeMinutes = dataAgeMinutes,
                stale = stale,
                lastError = lastError,
                lastErrorAt = lastErrorAt
            ),
            database = HealthcheckResponse.DatabaseInfo(
                latestRatesCount = latestRateRepository.count(),
                historyRatesCount = rateHistoryRepository.count(),
                historySnapshotsCount = rateHistoryRepository.countDistinctSnapshots(),
                historyStart = rateHistoryRepository.findHistoryStart(),
                historyEnd = rateHistoryRepository.findHistoryEnd(),
                apiKeysCount = apiKeyRepository.count(),
                apiUsageCount = apiKeyUsageRepository.count()
            ),
            apiUsage = apiUsageInfo
        )
    }
}
