package com.example.exchnage.domain.model

import java.math.BigDecimal

data class FxRatesSnapshot(
    val disclaimer: String? = null,
    val license: String? = null,
    val timestamp: Long? = null,
    val base: String,
    val rates: Map<String, BigDecimal>
)
