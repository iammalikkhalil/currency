package com.example.exchnage.data.datasource.local

import com.example.exchnage.domain.model.LatestRate
import org.springframework.data.jpa.repository.JpaRepository

interface LatestRateJpaRepository : JpaRepository<LatestRate, Long> {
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
