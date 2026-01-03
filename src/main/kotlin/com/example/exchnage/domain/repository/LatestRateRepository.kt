package com.example.exchnage.domain.repository

import com.example.exchnage.domain.model.LatestRate

interface LatestRateRepository {
    fun findAll(): List<LatestRate>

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

    fun saveAll(entries: List<LatestRate>): List<LatestRate>

    fun count(): Long
}
