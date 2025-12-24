package com.example.exchnage.rates.repository

import com.example.exchnage.rates.domain.LatestRate
import org.springframework.data.jpa.repository.JpaRepository

interface LatestRateRepository : JpaRepository<LatestRate, Long> {
    fun findByBaseCurrency(baseCurrency: String): List<LatestRate>

    fun findByBaseCurrencyAndTargetCurrency(
        baseCurrency: String,
        targetCurrency: String
    ): LatestRate?

    fun findByBaseCurrencyAndTargetCurrencyIn(
        baseCurrency: String,
        targetCurrency: Collection<String>
    ): List<LatestRate>

    fun findTopByOrderByFetchedAtDesc(): LatestRate?
}
