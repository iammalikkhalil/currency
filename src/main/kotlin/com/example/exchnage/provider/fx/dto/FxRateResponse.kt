package com.example.exchnage.provider.fx.dto

import java.math.BigDecimal

data class FxRateResponse(
    val disclaimer: String? = null,
    val license: String? = null,
    val timestamp: Long? = null,
    val base: String,
    val rates: Map<String, BigDecimal>
)
