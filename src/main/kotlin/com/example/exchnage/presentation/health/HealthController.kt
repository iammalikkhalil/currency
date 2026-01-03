package com.example.exchnage.presentation.health

import com.example.exchnage.domain.model.HealthStatus
import com.example.exchnage.domain.usecase.GetHealthStatusUseCase
import com.example.exchnage.infrastructure.config.HealthcheckProperties
import com.example.exchnage.presentation.health.dto.HealthcheckResponse
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ResponseStatusException
import org.springframework.http.HttpStatus

@RestController
class HealthController(
    private val healthService: GetHealthStatusUseCase,
    private val healthcheckProperties: HealthcheckProperties
) {

    @GetMapping("/healthcheck")
    fun healthcheck(): HealthcheckResponse {
        if (!healthcheckProperties.enabled) {
            throw ResponseStatusException(HttpStatus.NOT_FOUND)
        }
        return healthService.getStatus().toResponse()
    }
}

private fun HealthStatus.toResponse(): HealthcheckResponse {
    return HealthcheckResponse(
        status = status,
        requestId = requestId,
        time = time,
        app = HealthcheckResponse.AppInfo(
            startedAt = app.startedAt,
            uptimeSeconds = app.uptimeSeconds,
            activeProfiles = app.activeProfiles
        ),
        scheduler = HealthcheckResponse.SchedulerInfo(
            enabled = scheduler.enabled,
            frequency = scheduler.frequency,
            jitterMinutes = HealthcheckResponse.JitterRange(
                min = scheduler.jitterMinutes.min,
                max = scheduler.jitterMinutes.max
            ),
            jitterSeconds = HealthcheckResponse.JitterRange(
                min = scheduler.jitterSeconds.min,
                max = scheduler.jitterSeconds.max
            )
        ),
        provider = HealthcheckResponse.ProviderInfo(
            name = provider.name,
            baseUrl = provider.baseUrl,
            latestEndpoint = provider.latestEndpoint,
            timeoutSeconds = provider.timeoutSeconds
        ),
        fetch = HealthcheckResponse.FetchInfo(
            lastFetchAt = fetch.lastFetchAt,
            lastSnapshotId = fetch.lastSnapshotId,
            lastApiKeyId = fetch.lastApiKeyId,
            dataAgeMinutes = fetch.dataAgeMinutes,
            stale = fetch.stale,
            lastError = fetch.lastError,
            lastErrorAt = fetch.lastErrorAt
        ),
        database = HealthcheckResponse.DatabaseInfo(
            latestRatesCount = database.latestRatesCount,
            historyRatesCount = database.historyRatesCount,
            historySnapshotsCount = database.historySnapshotsCount,
            historyStart = database.historyStart,
            historyEnd = database.historyEnd,
            apiKeysCount = database.apiKeysCount,
            apiUsageCount = database.apiUsageCount
        ),
        apiUsage = HealthcheckResponse.ApiUsageInfo(
            window = apiUsage.window,
            windowStart = apiUsage.windowStart,
            totalRequests = apiUsage.totalRequests,
            keys = apiUsage.keys.map {
                HealthcheckResponse.ApiKeyUsageInfo(
                    id = it.id,
                    providerName = it.providerName,
                    status = it.status,
                    monthlyQuota = it.monthlyQuota,
                    requestCount = it.requestCount,
                    usagePercent = it.usagePercent,
                    lastUsedAt = it.lastUsedAt
                )
            }
        )
    )
}
