package com.example.exchnage.domain.model

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Index
import jakarta.persistence.Table
import java.math.BigDecimal
import java.time.Instant

@Entity
@Table(
    name = "exchange_rates_history",
    indexes = [Index(name = "idx_rates_history_snapshot", columnList = "snapshot_id")]
)
class RateHistory(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    @Column(name = "snapshot_id", length = 64, nullable = false)
    var snapshotId: String = "",
    @Column(name = "base_currency", length = 3, nullable = false)
    var baseCurrency: String = "",
    @Column(name = "target_currency", length = 3, nullable = false)
    var targetCurrency: String = "",
    @Column(name = "rate", precision = 19, scale = 6, nullable = false)
    var rate: BigDecimal = BigDecimal.ZERO,
    @Column(name = "fetched_at", nullable = false)
    var fetchedAt: Instant = Instant.EPOCH
)
