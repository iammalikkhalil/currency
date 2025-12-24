package com.example.exchnage.config

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties("degraded-mode")
data class DegradedModeProperties(
    var enabled: Boolean = true,
    var maxStaleHours: Long = 48
)
