package com.example.exchnage.apikeys.domain

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table

@Entity
@Table(name = "api_keys")
class ApiKey(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    @Column(name = "provider_name", length = 64, nullable = false)
    var providerName: String = "",
    @Column(name = "api_key", length = 255, nullable = false)
    var apiKey: String = "",
    @Column(name = "monthly_quota", nullable = false)
    var monthlyQuota: Int = 0,
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 32, nullable = false)
    var status: ApiKeyStatus = ApiKeyStatus.ACTIVE
)
