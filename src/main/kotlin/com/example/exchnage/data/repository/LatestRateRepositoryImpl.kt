package com.example.exchnage.data.repository

import com.example.exchnage.data.datasource.local.LatestRateJpaRepository
import com.example.exchnage.domain.model.LatestRate
import com.example.exchnage.domain.repository.LatestRateRepository
import org.springframework.stereotype.Repository

@Repository
class LatestRateRepositoryImpl(
    private val latestRateJpaRepository: LatestRateJpaRepository
) : LatestRateRepository {
    override fun findAll(): List<LatestRate> = latestRateJpaRepository.findAll()

    override fun findByBaseCurrency(baseCurrency: String): List<LatestRate> {
        return latestRateJpaRepository.findByBaseCurrency(baseCurrency)
    }

    override fun findByBaseCurrencyAndTargetCurrency(
        baseCurrency: String,
        targetCurrency: String
    ): LatestRate? {
        return latestRateJpaRepository.findByBaseCurrencyAndTargetCurrency(baseCurrency, targetCurrency)
    }

    override fun findByBaseCurrencyAndTargetCurrencyIn(
        baseCurrency: String,
        targetCurrency: Collection<String>
    ): List<LatestRate> {
        return latestRateJpaRepository.findByBaseCurrencyAndTargetCurrencyIn(baseCurrency, targetCurrency)
    }

    override fun findTopByOrderByFetchedAtDesc(): LatestRate? {
        return latestRateJpaRepository.findTopByOrderByFetchedAtDesc()
    }

    override fun saveAll(entries: List<LatestRate>): List<LatestRate> {
        return latestRateJpaRepository.saveAll(entries)
    }

    override fun count(): Long = latestRateJpaRepository.count()
}
