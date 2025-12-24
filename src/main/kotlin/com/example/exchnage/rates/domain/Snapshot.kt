package com.example.exchnage.rates.domain

import java.math.BigDecimal
import java.time.Instant

data class Snapshot(
    val baseCurrency: String,
    val fetchedAt: Instant,
    val rates: Map<String, BigDecimal>
)
