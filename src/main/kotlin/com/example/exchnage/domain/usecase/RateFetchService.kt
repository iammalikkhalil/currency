package com.example.exchnage.domain.usecase

import com.example.exchnage.domain.service.ApiKeySelector
import com.example.exchnage.domain.service.ApiKeyUsageTracker
import com.example.exchnage.domain.exception.ExternalApiException
import com.example.exchnage.domain.exception.KeyExhaustedException
import com.example.exchnage.infrastructure.config.ExchangeFetchProperties
import com.example.exchnage.infrastructure.config.ExchangeProperties
import com.example.exchnage.domain.gateway.FxProviderClient
import com.example.exchnage.infrastructure.config.FxProviderProperties
import com.example.exchnage.domain.model.FxRatesSnapshot
import com.example.exchnage.domain.model.Snapshot
import java.time.Instant
import kotlin.math.max
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service

@Service
class RateFetchService(
    private val fxProviderClient: FxProviderClient,
    private val exchangeProperties: ExchangeProperties,
    private val exchangeFetchProperties: ExchangeFetchProperties,
    private val fxProviderProperties: FxProviderProperties,
    private val apiKeySelector: ApiKeySelector,
    private val apiKeyUsageTracker: ApiKeyUsageTracker
) {
    private val logger = LoggerFactory.getLogger(RateFetchService::class.java)

    fun fetchLatestSnapshot(): FetchResult {
        logger.info("Resolving API key for provider {}", fxProviderProperties.name)
        val window = apiKeyUsageTracker.resolveWindow()
        val windowStart = apiKeyUsageTracker.currentWindowStart(window)

        val apiKey = apiKeySelector.selectKeyOrNullIfNone(
            fxProviderProperties.name,
            window,
            windowStart
        )

        val appId = apiKey?.apiKey
            ?: fxProviderProperties.appId
            ?: throw KeyExhaustedException("No API keys configured in DB and no provider app id set")

        logger.info("Selected API key id {}", apiKey?.id ?: "fallback")
        logger.info("Fetching rates for base {}", exchangeProperties.baseCurrency)

        val response = fetchWithRetry(appId, exchangeProperties.baseCurrency)

        if (response.rates.isEmpty()) {
            throw ExternalApiException("FX provider returned empty rates")
        }

        if (!response.base.equals(exchangeProperties.baseCurrency, ignoreCase = true)) {
            throw ExternalApiException("FX provider base currency mismatch")
        }

        val fetchedAt = response.timestamp?.let { Instant.ofEpochSecond(it) } ?: Instant.now()

        logger.info("Provider response: {} rates", response.rates.size)
        val snapshot = Snapshot(
            baseCurrency = exchangeProperties.baseCurrency,
            fetchedAt = fetchedAt,
            rates = response.rates
        )

        if (apiKey != null) {
            logger.info("Recording API usage for key {}", apiKey.id)
            apiKeyUsageTracker.recordUsage(apiKey)
        }

        return FetchResult(snapshot, apiKey?.id)
    }

    private fun fetchWithRetry(appId: String, baseCurrency: String): FxRatesSnapshot {
        val maxAttempts = max(exchangeFetchProperties.retry.maxAttempts, 1)
        val backoffMillis = exchangeFetchProperties.retry.backoffSeconds * 1000
        var attempt = 1

        while (true) {
            try {
                return fxProviderClient.fetchLatestRates(appId, baseCurrency)
            } catch (ex: ExternalApiException) {
                if (attempt >= maxAttempts) {
                    throw ex
                }
                logger.warn("Provider call failed (attempt {}/{}): {}", attempt, maxAttempts, ex.message)
            } catch (ex: Exception) {
                if (attempt >= maxAttempts) {
                    throw ex
                }
                logger.warn("Provider call failed (attempt {}/{}): {}", attempt, maxAttempts, ex.message)
            }

            attempt += 1
            if (backoffMillis > 0) {
                Thread.sleep(backoffMillis)
            }
        }
    }
}
