package com.example.exchnage.data.datasource.remote.dto

import java.math.BigDecimal

data class FxRateResponseDto(
    val disclaimer: String? = null,
    val license: String? = null,
    val timestamp: Long? = null,
    val base: String,
    val rates: Map<String, BigDecimal>
)
