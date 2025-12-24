package com.example.exchnage.apikeys.domain

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import jakarta.persistence.UniqueConstraint
import java.time.Instant
import java.time.LocalDate

@Entity
@Table(
    name = "api_usage_stats",
    uniqueConstraints = [UniqueConstraint(columnNames = ["api_key_id", "time_window", "window_start"])]
)
class ApiKeyUsage(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "api_key_id", nullable = false)
    var apiKey: ApiKey? = null,
    @Column(name = "request_count", nullable = false)
    var requestCount: Long = 0,
    @Enumerated(EnumType.STRING)
    @Column(name = "time_window", length = 16, nullable = false)
    var timeWindow: ApiUsageWindow = ApiUsageWindow.MONTHLY,
    @Column(name = "window_start", nullable = false)
    var windowStart: LocalDate = LocalDate.of(1970, 1, 1),
    @Column(name = "last_used_at")
    var lastUsedAt: Instant? = null
)
