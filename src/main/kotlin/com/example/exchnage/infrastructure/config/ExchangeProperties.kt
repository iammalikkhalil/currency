package com.example.exchnage.infrastructure.config

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties("exchange")
data class ExchangeProperties(
    var baseCurrency: String = "USD"
)
