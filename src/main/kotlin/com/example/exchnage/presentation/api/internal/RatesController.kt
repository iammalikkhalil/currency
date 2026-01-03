package com.example.exchnage.presentation.api.internal

import com.example.exchnage.presentation.api.internal.dto.HistoricalRateResponse
import com.example.exchnage.presentation.api.internal.dto.RatesResponse
import com.example.exchnage.domain.exception.NoRatesFoundException
import com.example.exchnage.infrastructure.config.ExchangeFetchProperties
import com.example.exchnage.infrastructure.config.ExchangeProperties
import com.example.exchnage.infrastructure.config.FxProviderProperties
import com.example.exchnage.domain.usecase.RateQueryService
import java.time.Instant
import java.util.UUID
import org.slf4j.LoggerFactory
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/internal/rates")
class RatesController(
    private val rateQueryService: RateQueryService,
    private val exchangeProperties: ExchangeProperties,
    private val exchangeFetchProperties: ExchangeFetchProperties,
    private val fxProviderProperties: FxProviderProperties
) {
    private val logger = LoggerFactory.getLogger(RatesController::class.java)

    @GetMapping("/latest")
    fun latestRates(
        @RequestParam(required = false) base: String?,
        @RequestParam(required = false) target: String?
    ): RatesResponse {
        val effectiveBase = if (base == null && target != null) {
            exchangeProperties.baseCurrency
        } else {
            base
        }
        logger.info("Request latest rates base={} target={}", effectiveBase, target)
        val results = rateQueryService
            .getLatestRates(effectiveBase, target)
        if (results.isEmpty()) {
            throw NoRatesFoundException("No latest rates found")
        }

        val updatedAt = results.maxOf { it.fetchedAt }
        val rates = results.associate { it.targetCurrency to it.rate }

        return RatesResponse(
            requestId = UUID.randomUUID().toString(),
            baseCurrency = (effectiveBase ?: exchangeProperties.baseCurrency).uppercase(),
            updatedAt = updatedAt,
            ttlSeconds = resolveTtlSeconds(),
            source = fxProviderProperties.name,
            rates = rates
        )
    }

    @GetMapping("/history")
    fun historicalRates(
        @RequestParam base: String,
        @RequestParam target: String,
        @RequestParam from: String,
        @RequestParam to: String
    ): List<HistoricalRateResponse> {
        logger.info("Request history base={} target={} from={} to={}", base, target, from, to)
        val fromInstant = Instant.parse(from)
        val toInstant = Instant.parse(to)

        return rateQueryService
            .getHistory(base, target, fromInstant, toInstant)
            .map {
                HistoricalRateResponse(
                    baseCurrency = it.baseCurrency,
                    targetCurrency = it.targetCurrency,
                    rate = it.rate,
                    fetchedAt = it.fetchedAt,
                    snapshotId = it.snapshotId
                )
            }
    }

    private fun resolveTtlSeconds(): Long {
        return exchangeFetchProperties.resolveFixedDelayMs() / 1000
    }
}
