package com.example.exchnage.domain.usecase

import com.example.exchnage.domain.repository.RateHistoryRepository
import com.example.exchnage.infrastructure.config.HistoryRetentionProperties
import java.time.Instant
import java.time.temporal.ChronoUnit
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class CleanupHistoryUseCase(
    private val rateHistoryRepository: RateHistoryRepository,
    private val historyRetentionProperties: HistoryRetentionProperties
) {
    private val logger = LoggerFactory.getLogger(CleanupHistoryUseCase::class.java)

    @Transactional
    fun cleanup(): Long {
        val retentionDays = historyRetentionProperties.retentionDays
        if (retentionDays <= 0) {
            logger.info("History retention disabled (retention-days <= 0)")
            return 0
        }

        val cutoff = Instant.now().minus(retentionDays, ChronoUnit.DAYS)
        val deleted = rateHistoryRepository.deleteByFetchedAtBefore(cutoff)
        logger.info("History cleanup removed {} entries older than {}", deleted, cutoff)
        return deleted
    }
}
