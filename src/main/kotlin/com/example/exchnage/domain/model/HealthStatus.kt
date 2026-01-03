package com.example.exchnage.domain.model

import java.time.Instant

data class HealthStatus(
    val status: String,
    val requestId: String,
    val time: Instant,
    val app: AppInfo,
    val scheduler: SchedulerInfo,
    val provider: ProviderInfo,
    val fetch: FetchInfo,
    val database: DatabaseInfo,
    val apiUsage: ApiUsageInfo
) {
    data class AppInfo(
        val startedAt: Instant,
        val uptimeSeconds: Long,
        val activeProfiles: List<String>
    )

    data class SchedulerInfo(
        val enabled: Boolean,
        val frequency: String,
        val jitterMinutes: JitterRange,
        val jitterSeconds: JitterRange
    )

    data class ProviderInfo(
        val name: String,
        val baseUrl: String,
        val latestEndpoint: String,
        val timeoutSeconds: Long
    )

    data class FetchInfo(
        val lastFetchAt: Instant?,
        val lastSnapshotId: String?,
        val lastApiKeyId: Long?,
        val dataAgeMinutes: Long?,
        val stale: Boolean?,
        val lastError: String?,
        val lastErrorAt: Instant?
    )

    data class DatabaseInfo(
        val latestRatesCount: Long,
        val historyRatesCount: Long,
        val historySnapshotsCount: Long,
        val historyStart: Instant?,
        val historyEnd: Instant?,
        val apiKeysCount: Long,
        val apiUsageCount: Long
    )

    data class ApiUsageInfo(
        val window: String,
        val windowStart: String,
        val totalRequests: Long,
        val keys: List<ApiKeyUsageInfo>
    )

    data class ApiKeyUsageInfo(
        val id: Long,
        val providerName: String,
        val status: String,
        val monthlyQuota: Int,
        val requestCount: Long,
        val usagePercent: Int?,
        val lastUsedAt: Instant?
    )

    data class JitterRange(
        val min: Int,
        val max: Int
    )
}
