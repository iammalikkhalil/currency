package com.example.exchnage.domain.gateway

import com.example.exchnage.domain.model.FxRatesSnapshot

interface FxProviderClient {
    fun fetchLatestRates(appId: String, baseCurrency: String): FxRatesSnapshot
}
