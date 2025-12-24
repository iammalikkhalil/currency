package com.example.exchnage.rates.service

import com.example.exchnage.apikeys.service.ApiKeySelector
import com.example.exchnage.apikeys.service.ApiKeyUsageTracker
import com.example.exchnage.common.exceptions.ExternalApiException
import com.example.exchnage.common.exceptions.KeyExhaustedException
import com.example.exchnage.config.ExchangeProperties
import com.example.exchnage.provider.fx.FxProviderClient
import com.example.exchnage.provider.fx.config.FxProviderProperties
import com.example.exchnage.rates.domain.Snapshot
import java.time.Instant
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service

@Service
class RateFetchService(
    private val fxProviderClient: FxProviderClient,
    private val exchangeProperties: ExchangeProperties,
    private val fxProviderProperties: FxProviderProperties,
    private val apiKeySelector: ApiKeySelector,
    private val apiKeyUsageTracker: ApiKeyUsageTracker
) {
    private val logger = LoggerFactory.getLogger(RateFetchService::class.java)

    fun fetchLatestSnapshot(): FetchResult {
        logger.info("🔍 Resolving API key for provider {}", fxProviderProperties.name)
        val window = apiKeyUsageTracker.resolveWindow()
        val windowStart = apiKeyUsageTracker.currentWindowStart(window)

        val apiKey = apiKeySelector.selectKeyOrNullIfNone(
            fxProviderProperties.name,
            window,
            windowStart
        )

        val appId = apiKey?.apiKey
            ?: throw KeyExhaustedException("No API keys configured in DB")

        logger.info("🔑 Selected API key id {}", apiKey.id)

        logger.info("🌍 Fetching rates for base {}", exchangeProperties.baseCurrency)
        val response = fxProviderClient.fetchLatestRates(appId, exchangeProperties.baseCurrency)

        if (response.rates.isEmpty()) {
            throw ExternalApiException("FX provider returned empty rates")
        }

        if (!response.base.equals(exchangeProperties.baseCurrency, ignoreCase = true)) {
            throw ExternalApiException("FX provider base currency mismatch")
        }

        val fetchedAt = response.timestamp?.let { Instant.ofEpochSecond(it) } ?: Instant.now()

        logger.info("📊 Provider response: {} rates", response.rates.size)
        val snapshot = Snapshot(
            baseCurrency = exchangeProperties.baseCurrency,
            fetchedAt = fetchedAt,
            rates = response.rates
        )

        if (apiKey != null) {
            logger.info("🧾 Recording API usage for key {}", apiKey.id)
            apiKeyUsageTracker.recordUsage(apiKey)
        }

        return FetchResult(snapshot, apiKey?.id)
    }
}
