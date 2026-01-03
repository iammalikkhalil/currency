package com.example.exchnage.infrastructure.config

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties("healthcheck")
data class HealthcheckProperties(
    var enabled: Boolean = true,
    var exposeDashboard: Boolean = true,
    var showApiUsage: Boolean = true,
    var showActiveKey: Boolean = true
)
