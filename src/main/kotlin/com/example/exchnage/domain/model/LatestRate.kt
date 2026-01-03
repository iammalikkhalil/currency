package com.example.exchnage.domain.model

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import jakarta.persistence.UniqueConstraint
import java.math.BigDecimal
import java.time.Instant

@Entity
@Table(
    name = "latest_exchange_rates",
    uniqueConstraints = [UniqueConstraint(columnNames = ["base_currency", "target_currency"])]
)
class LatestRate(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    @Column(name = "base_currency", length = 3, nullable = false)
    var baseCurrency: String = "",
    @Column(name = "target_currency", length = 3, nullable = false)
    var targetCurrency: String = "",
    @Column(name = "rate", precision = 19, scale = 6, nullable = false)
    var rate: BigDecimal = BigDecimal.ZERO,
    @Column(name = "fetched_at", nullable = false)
    var fetchedAt: Instant = Instant.EPOCH
)
