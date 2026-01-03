package com.example.exchnage.domain.usecase

import com.example.exchnage.domain.model.LatestRate
import com.example.exchnage.domain.model.RateHistory
import com.example.exchnage.domain.model.Snapshot
import com.example.exchnage.domain.repository.LatestRateRepository
import com.example.exchnage.domain.repository.RateHistoryRepository
import java.util.UUID
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class RatePersistenceService(
    private val latestRateRepository: LatestRateRepository,
    private val rateHistoryRepository: RateHistoryRepository
) {
    private val logger = LoggerFactory.getLogger(RatePersistenceService::class.java)

    @Transactional
    fun persistSnapshot(snapshot: Snapshot): String {
        val snapshotId = UUID.randomUUID().toString()
        val fetchedAt = snapshot.fetchedAt
        val baseCurrency = snapshot.baseCurrency.uppercase()

        logger.info("💾 Persisting snapshot {} with {} rates", snapshotId, snapshot.rates.size)
        val historyEntries = snapshot.rates.map { (target, rate) ->
            RateHistory(
                snapshotId = snapshotId,
                baseCurrency = baseCurrency,
                targetCurrency = target.uppercase(),
                rate = rate,
                fetchedAt = fetchedAt
            )
        }

        rateHistoryRepository.saveAll(historyEntries)
        logger.info("🧾 History entries saved: {}", historyEntries.size)

        val targets = snapshot.rates.keys.map { it.uppercase() }
        val existing = latestRateRepository
            .findByBaseCurrencyAndTargetCurrencyIn(baseCurrency, targets)
            .associateBy { it.targetCurrency.uppercase() }

        val latestEntries = snapshot.rates.map { (target, rate) ->
            val normalizedTarget = target.uppercase()
            val current = existing[normalizedTarget]
            if (current != null) {
                current.rate = rate
                current.fetchedAt = fetchedAt
                current.baseCurrency = baseCurrency
                current.targetCurrency = normalizedTarget
                current
            } else {
                LatestRate(
                    baseCurrency = baseCurrency,
                    targetCurrency = normalizedTarget,
                    rate = rate,
                    fetchedAt = fetchedAt
                )
            }
        }

        latestRateRepository.saveAll(latestEntries)
        logger.info("📌 Latest rates upserted: {}", latestEntries.size)

        return snapshotId
    }
}
