package com.example.exchnage.infrastructure.config

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.stereotype.Component

@Component
@ConfigurationProperties("exchange.history")
data class HistoryRetentionProperties(
    var retentionDays: Long = 7
)
