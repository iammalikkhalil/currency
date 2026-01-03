package com.example.exchnage.presentation.health.dto

import com.fasterxml.jackson.annotation.JsonProperty
import java.time.Instant

data class HealthcheckResponse(
    @JsonProperty("status")
    val status: String,
    @JsonProperty("request_id")
    val requestId: String,
    @JsonProperty("time")
    val time: Instant,
    @JsonProperty("app")
    val app: AppInfo,
    @JsonProperty("scheduler")
    val scheduler: SchedulerInfo,
    @JsonProperty("provider")
    val provider: ProviderInfo,
    @JsonProperty("fetch")
    val fetch: FetchInfo,
    @JsonProperty("database")
    val database: DatabaseInfo,
    @JsonProperty("api_usage")
    val apiUsage: ApiUsageInfo
) {
    data class AppInfo(
        @JsonProperty("started_at")
        val startedAt: Instant,
        @JsonProperty("uptime_seconds")
        val uptimeSeconds: Long,
        @JsonProperty("active_profiles")
        val activeProfiles: List<String>
    )

    data class SchedulerInfo(
        @JsonProperty("enabled")
        val enabled: Boolean,
        @JsonProperty("frequency")
        val frequency: String,
        @JsonProperty("jitter_minutes")
        val jitterMinutes: JitterRange,
        @JsonProperty("jitter_seconds")
        val jitterSeconds: JitterRange
    )

    data class ProviderInfo(
        @JsonProperty("name")
        val name: String,
        @JsonProperty("base_url")
        val baseUrl: String,
        @JsonProperty("latest_endpoint")
        val latestEndpoint: String,
        @JsonProperty("timeout_seconds")
        val timeoutSeconds: Long
    )

    data class FetchInfo(
        @JsonProperty("last_fetch_at")
        val lastFetchAt: Instant?,
        @JsonProperty("last_snapshot_id")
        val lastSnapshotId: String?,
        @JsonProperty("last_api_key_id")
        val lastApiKeyId: Long?,
        @JsonProperty("data_age_minutes")
        val dataAgeMinutes: Long?,
        @JsonProperty("stale")
        val stale: Boolean?,
        @JsonProperty("last_error")
        val lastError: String?,
        @JsonProperty("last_error_at")
        val lastErrorAt: Instant?
    )

    data class DatabaseInfo(
        @JsonProperty("latest_rates_count")
        val latestRatesCount: Long,
        @JsonProperty("history_rates_count")
        val historyRatesCount: Long,
        @JsonProperty("history_snapshots_count")
        val historySnapshotsCount: Long,
        @JsonProperty("history_start")
        val historyStart: Instant?,
        @JsonProperty("history_end")
        val historyEnd: Instant?,
        @JsonProperty("api_keys_count")
        val apiKeysCount: Long,
        @JsonProperty("api_usage_count")
        val apiUsageCount: Long
    )

    data class ApiUsageInfo(
        @JsonProperty("window")
        val window: String,
        @JsonProperty("window_start")
        val windowStart: String,
        @JsonProperty("total_requests")
        val totalRequests: Long,
        @JsonProperty("keys")
        val keys: List<ApiKeyUsageInfo>
    )

    data class ApiKeyUsageInfo(
        @JsonProperty("id")
        val id: Long,
        @JsonProperty("provider_name")
        val providerName: String,
        @JsonProperty("status")
        val status: String,
        @JsonProperty("monthly_quota")
        val monthlyQuota: Int,
        @JsonProperty("request_count")
        val requestCount: Long,
        @JsonProperty("usage_percent")
        val usagePercent: Int?,
        @JsonProperty("last_used_at")
        val lastUsedAt: Instant?
    )

    data class JitterRange(
        @JsonProperty("min")
        val min: Int,
        @JsonProperty("max")
        val max: Int
    )
}
