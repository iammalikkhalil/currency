package com.example.exchnage.domain.usecase

import com.example.exchnage.domain.model.LatestRate
import com.example.exchnage.domain.model.RateHistory
import com.example.exchnage.domain.repository.LatestRateRepository
import com.example.exchnage.domain.repository.RateHistoryRepository
import java.time.Instant
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service

@Service
class RateQueryService(
    private val latestRateRepository: LatestRateRepository,
    private val rateHistoryRepository: RateHistoryRepository
) {
    private val logger = LoggerFactory.getLogger(RateQueryService::class.java)

    fun getLatestRates(baseCurrency: String?, targetCurrency: String?): List<LatestRate> {
        val normalizedBase = baseCurrency?.uppercase()
        val normalizedTarget = targetCurrency?.uppercase()

        logger.info("📥 Query latest rates base={} target={}", normalizedBase, normalizedTarget)
        return when {
            normalizedBase == null && normalizedTarget == null -> latestRateRepository.findAll()
            normalizedBase != null && normalizedTarget == null -> latestRateRepository.findByBaseCurrency(normalizedBase)
            normalizedBase != null && normalizedTarget != null -> {
                latestRateRepository
                    .findByBaseCurrencyAndTargetCurrency(normalizedBase, normalizedTarget)
                    ?.let { listOf(it) }
                    ?: emptyList()
            }
            else -> emptyList()
        }
    }

    fun getHistory(
        baseCurrency: String,
        targetCurrency: String,
        from: Instant,
        to: Instant
    ): List<RateHistory> {
        logger.info("📚 Query history base={} target={} from={} to={}", baseCurrency, targetCurrency, from, to)
        return rateHistoryRepository
            .findByBaseCurrencyAndTargetCurrencyAndFetchedAtBetweenOrderByFetchedAtDesc(
                baseCurrency.uppercase(),
                targetCurrency.uppercase(),
                from,
                to
            )
    }
}
