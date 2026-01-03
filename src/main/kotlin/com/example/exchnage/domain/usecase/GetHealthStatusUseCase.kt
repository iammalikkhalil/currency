package com.example.exchnage.domain.usecase

import com.example.exchnage.domain.model.HealthStatus
import com.example.exchnage.domain.repository.ApiKeyRepository
import com.example.exchnage.domain.repository.ApiKeyUsageRepository
import com.example.exchnage.domain.repository.LatestRateRepository
import com.example.exchnage.domain.repository.RateHistoryRepository
import com.example.exchnage.domain.service.ApiKeyUsageTracker
import com.example.exchnage.infrastructure.config.DegradedModeProperties
import com.example.exchnage.infrastructure.config.ExchangeFetchProperties
import com.example.exchnage.infrastructure.config.FxProviderProperties
import com.example.exchnage.infrastructure.config.HealthcheckProperties
import java.time.Duration
import java.time.Instant
import java.time.ZoneOffset
import java.util.UUID
import org.slf4j.LoggerFactory
import org.springframework.core.env.Environment
import org.springframework.stereotype.Service

@Service
class GetHealthStatusUseCase(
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
    private val logger = LoggerFactory.getLogger(GetHealthStatusUseCase::class.java)
    private val startedAt = Instant.now()

    fun getStatus(): HealthStatus {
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
            HealthStatus.ApiKeyUsageInfo(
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
            HealthStatus.ApiUsageInfo(
                window = window.name.lowercase(),
                windowStart = windowStart.atStartOfDay().atOffset(ZoneOffset.UTC).toString(),
                totalRequests = totalRequests,
                keys = keyUsageInfo
            )
        } else {
            HealthStatus.ApiUsageInfo(
                window = "disabled",
                windowStart = "",
                totalRequests = 0,
                keys = emptyList()
            )
        }

        return HealthStatus(
            status = "UP",
            requestId = UUID.randomUUID().toString(),
            time = now,
            app = HealthStatus.AppInfo(
                startedAt = startedAt,
                uptimeSeconds = uptimeSeconds,
                activeProfiles = profiles
            ),
            scheduler = HealthStatus.SchedulerInfo(
                enabled = exchangeFetchProperties.enabled,
                frequency = exchangeFetchProperties.frequency,
                jitterMinutes = HealthStatus.JitterRange(
                    min = exchangeFetchProperties.jitterMinutes.min,
                    max = exchangeFetchProperties.jitterMinutes.max
                ),
                jitterSeconds = HealthStatus.JitterRange(
                    min = exchangeFetchProperties.jitterSeconds.min,
                    max = exchangeFetchProperties.jitterSeconds.max
                )
            ),
            provider = HealthStatus.ProviderInfo(
                name = fxProviderProperties.name,
                baseUrl = fxProviderProperties.baseUrl,
                latestEndpoint = fxProviderProperties.endpoints.latest,
                timeoutSeconds = fxProviderProperties.timeoutSeconds
            ),
            fetch = HealthStatus.FetchInfo(
                lastFetchAt = lastFetchAt,
                lastSnapshotId = fetchStateTracker.getLastSnapshotId(),
                lastApiKeyId = activeKeyId,
                dataAgeMinutes = dataAgeMinutes,
                stale = stale,
                lastError = lastError,
                lastErrorAt = lastErrorAt
            ),
            database = HealthStatus.DatabaseInfo(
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
