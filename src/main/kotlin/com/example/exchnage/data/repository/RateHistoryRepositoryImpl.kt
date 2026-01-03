package com.example.exchnage.data.repository

import com.example.exchnage.data.datasource.local.RateHistoryJpaRepository
import com.example.exchnage.domain.model.RateHistory
import com.example.exchnage.domain.repository.RateHistoryRepository
import java.time.Instant
import org.springframework.stereotype.Repository

@Repository
class RateHistoryRepositoryImpl(
    private val rateHistoryJpaRepository: RateHistoryJpaRepository
) : RateHistoryRepository {
    override fun findByBaseCurrencyAndTargetCurrencyAndFetchedAtBetweenOrderByFetchedAtDesc(
        baseCurrency: String,
        targetCurrency: String,
        from: Instant,
        to: Instant
    ): List<RateHistory> {
        return rateHistoryJpaRepository
            .findByBaseCurrencyAndTargetCurrencyAndFetchedAtBetweenOrderByFetchedAtDesc(
                baseCurrency,
                targetCurrency,
                from,
                to
            )
    }

    override fun saveAll(entries: List<RateHistory>): List<RateHistory> {
        return rateHistoryJpaRepository.saveAll(entries)
    }

    override fun count(): Long = rateHistoryJpaRepository.count()

    override fun countDistinctSnapshots(): Long = rateHistoryJpaRepository.countDistinctSnapshots()

    override fun findHistoryStart(): Instant? = rateHistoryJpaRepository.findHistoryStart()

    override fun findHistoryEnd(): Instant? = rateHistoryJpaRepository.findHistoryEnd()

    override fun deleteByFetchedAtBefore(cutoff: Instant): Long {
        return rateHistoryJpaRepository.deleteByFetchedAtBefore(cutoff)
    }
}
