package com.example.exchnage.provider.fx

import com.example.exchnage.common.exceptions.ExternalApiException
import com.example.exchnage.provider.fx.config.FxProviderProperties
import com.example.exchnage.provider.fx.dto.FxRateResponse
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

    override fun fetchLatestRates(appId: String, baseCurrency: String): FxRateResponse {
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
                .bodyToMono(FxRateResponse::class.java)
                .timeout(Duration.ofSeconds(properties.timeoutSeconds))
                .block()

            logger.info("FX response received")
            return response ?: throw ExternalApiException("Empty response from FX provider")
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
