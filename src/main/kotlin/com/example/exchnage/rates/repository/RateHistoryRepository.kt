package com.example.exchnage.rates.repository

import com.example.exchnage.rates.domain.RateHistory
import java.time.Instant
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query

interface RateHistoryRepository : JpaRepository<RateHistory, Long> {
    fun findByBaseCurrencyAndTargetCurrencyAndFetchedAtBetweenOrderByFetchedAtDesc(
        baseCurrency: String,
        targetCurrency: String,
        from: Instant,
        to: Instant
    ): List<RateHistory>

    @Query("select count(distinct r.snapshotId) from RateHistory r")
    fun countDistinctSnapshots(): Long

    @Query("select min(r.fetchedAt) from RateHistory r")
    fun findHistoryStart(): Instant?

    @Query("select max(r.fetchedAt) from RateHistory r")
    fun findHistoryEnd(): Instant?
}
