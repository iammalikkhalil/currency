package com.example.exchnage.presentation.api.internal.dto

import java.math.BigDecimal
import java.time.Instant

data class HistoricalRateResponse(
    val baseCurrency: String,
    val targetCurrency: String,
    val rate: BigDecimal,
    val fetchedAt: Instant,
    val snapshotId: String
)
