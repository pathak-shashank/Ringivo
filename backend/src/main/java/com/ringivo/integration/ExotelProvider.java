package com.ringivo.integration;

import com.ringivo.config.ExotelProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Map;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class ExotelProvider implements TelephonyProvider {
    private static final String PROVIDER = "EXOTEL";

    private final ExotelProperties properties;
    private final RestClient.Builder restClientBuilder;

    @Override
    public ProviderCallResponse createCall(String to, String from, String flowUrl) {
        if (!properties.enabled()) {
            return new ProviderCallResponse(PROVIDER, "local-call-" + UUID.randomUUID(), "SIMULATED");
        }

        restClientBuilder.baseUrl(properties.baseUrl()).build()
                .post()
                .uri("/Accounts/{accountSid}/Calls/connect", properties.accountSid())
                .headers(headers -> headers.setBasicAuth(properties.apiKey(), properties.apiToken()))
                .body(Map.of(
                        "From", from,
                        "To", to,
                        "CallerId", properties.callerId(),
                        "Url", flowUrl
                ))
                .retrieve()
                .toBodilessEntity();
        return new ProviderCallResponse(PROVIDER, null, "ACCEPTED");
    }

    @Override
    public ProviderCallResponse fetchCallStatus(String callSid) {
        if (!properties.enabled()) {
            return new ProviderCallResponse(PROVIDER, callSid, "SIMULATED_COMPLETED");
        }

        restClientBuilder.baseUrl(properties.baseUrl()).build()
                .get()
                .uri("/Accounts/{accountSid}/Calls/{callSid}", properties.accountSid(), callSid)
                .headers(headers -> headers.setBasicAuth(properties.apiKey(), properties.apiToken()))
                .retrieve()
                .toBodilessEntity();
        return new ProviderCallResponse(PROVIDER, callSid, "FETCHED");
    }

    @Override
    public Map<String, Object> processWebhook(Map<String, Object> payload) {
        return Map.copyOf(payload);
    }
}
