package com.example.exchnage.provider.fx

import com.example.exchnage.provider.fx.dto.FxRateResponse

interface FxProviderClient {
    fun fetchLatestRates(appId: String, baseCurrency: String): FxRateResponse
}
