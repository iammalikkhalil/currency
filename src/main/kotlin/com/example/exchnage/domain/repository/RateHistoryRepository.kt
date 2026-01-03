package com.example.exchnage.domain.repository

import com.example.exchnage.domain.model.RateHistory
import java.time.Instant

interface RateHistoryRepository {
    fun findByBaseCurrencyAndTargetCurrencyAndFetchedAtBetweenOrderByFetchedAtDesc(
        baseCurrency: String,
        targetCurrency: String,
        from: Instant,
        to: Instant
    ): List<RateHistory>

    fun saveAll(entries: List<RateHistory>): List<RateHistory>

    fun count(): Long

    fun countDistinctSnapshots(): Long

    fun findHistoryStart(): Instant?

    fun findHistoryEnd(): Instant?

    fun deleteByFetchedAtBefore(cutoff: Instant): Long
}
