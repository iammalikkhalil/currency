package com.example.exchnage.config

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties("exchange")
data class ExchangeProperties(
    var baseCurrency: String = "USD"
)
