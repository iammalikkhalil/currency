package com.example.exchnage.data.datasource.remote

import com.example.exchnage.data.datasource.remote.dto.FxRateResponseDto
import com.example.exchnage.domain.exception.ExternalApiException
import com.example.exchnage.domain.gateway.FxProviderClient
import com.example.exchnage.domain.model.FxRatesSnapshot
import com.example.exchnage.infrastructure.config.FxProviderProperties
import java.time.Duration
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.reactive.function.client.WebClientRequestException
import org.springframework.web.reactive.function.client.WebClientResponseException

@Component
class OpenExchangeRatesClient(
    webClientBuilder: WebClient.Builder,
    private val properties: FxProviderProperties
) : FxProviderClient {

    private val logger = LoggerFactory.getLogger(OpenExchangeRatesClient::class.java)
    private val webClient: WebClient = webClientBuilder
        .baseUrl(properties.baseUrl)
        .build()

    override fun fetchLatestRates(appId: String, baseCurrency: String): FxRatesSnapshot {
        try {
            logger.info("Requesting FX rates from {}", properties.baseUrl)
            val response = webClient.get()
                .uri { uriBuilder ->
                    uriBuilder
                        .path(properties.endpoints.latest)
                        .queryParam("app_id", appId)
                        .queryParam("base", baseCurrency)
                        .build()
                }
                .retrieve()
                .bodyToMono(FxRateResponseDto::class.java)
                .timeout(Duration.ofSeconds(properties.timeoutSeconds))
                .block()

            logger.info("FX response received")
            val dto = response ?: throw ExternalApiException("Empty response from FX provider")
            return FxRatesSnapshot(
                disclaimer = dto.disclaimer,
                license = dto.license,
                timestamp = dto.timestamp,
                base = dto.base,
                rates = dto.rates
            )
        } catch (ex: ExternalApiException) {
            throw ex
        } catch (ex: WebClientResponseException) {
            throw ExternalApiException(
                "FX provider error: ${ex.statusCode.value()} ${ex.statusText}"
            )
        } catch (ex: WebClientRequestException) {
            throw ExternalApiException("FX provider request failed: ${ex.message}")
        } catch (ex: Exception) {
            throw ExternalApiException("FX provider request failed: ${ex.message}")
        }
    }
}
