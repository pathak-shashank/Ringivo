package com.ringivo.integration;

import com.ringivo.config.WhatsappProperties;
import com.ringivo.entity.Clinic;
import com.ringivo.service.ClinicWhatsappSettingsService;
import com.ringivo.service.SecretCryptoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class MetaCloudWhatsappProvider implements WhatsappProvider {
    private static final String PROVIDER = "META_CLOUD_WHATSAPP";

    private final WhatsappProperties properties;
    private final RestClient.Builder restClientBuilder;
    private final ClinicWhatsappSettingsService clinicWhatsappSettingsService;
    private final SecretCryptoService secretCryptoService;

    @Override
    public ProviderMessageResponse sendTemplate(String to, String templateName, Map<String, String> parameters) {
        return sendTemplate(null, to, templateName, parameters);
    }

    @Override
    public ProviderMessageResponse sendTemplate(Clinic clinic, String to, String templateName, Map<String, String> parameters) {
        Map<String, Object> request = Map.of(
                "messaging_product", "whatsapp",
                "to", to,
                "type", "template",
                "template", Map.of(
                        "name", templateName,
                        "language", Map.of("code", "en"),
                        "components", List.of(Map.of("type", "body", "parameters", parameters.entrySet().stream()
                                .map(entry -> Map.of("type", "text", "text", entry.getValue()))
                                .toList()))
                )
        );
        return send(clinic, request, "template-" + templateName);
    }

    @Override
    public ProviderMessageResponse sendText(String to, String text) {
        return sendText(null, to, text);
    }

    @Override
    public ProviderMessageResponse sendText(Clinic clinic, String to, String text) {
        return send(clinic, Map.of(
                "messaging_product", "whatsapp",
                "to", to,
                "type", "text",
                "text", Map.of("body", text)
        ), "text");
    }

    @Override
    public ProviderMessageResponse sendInteractiveButtons(String to, String text, List<String> buttons) {
        return sendInteractiveButtons(null, to, text, buttons);
    }

    @Override
    public ProviderMessageResponse sendInteractiveButtons(Clinic clinic, String to, String text, List<String> buttons) {
        List<Map<String, Object>> buttonPayload = buttons.stream()
                .map(button -> Map.<String, Object>of(
                        "type", "reply",
                        "reply", Map.of("id", button.toLowerCase().replace(" ", "_"), "title", button)))
                .toList();
        return send(clinic, Map.of(
                "messaging_product", "whatsapp",
                "to", to,
                "type", "interactive",
                "interactive", Map.of(
                        "type", "button",
                        "body", Map.of("text", text),
                        "action", Map.of("buttons", buttonPayload)
                )
        ), "interactive");
    }

    private ProviderMessageResponse send(Clinic clinic, Map<String, Object> request, String simulationType) {
        Credentials credentials = credentials(clinic);
        if (!credentials.enabled()) {
            return simulated(simulationType);
        }
        restClientBuilder.baseUrl(properties.baseUrl()).build()
                .post()
                .uri("/{phoneNumberId}/messages", credentials.phoneNumberId())
                .header("Authorization", "Bearer " + credentials.accessToken())
                .body(request)
                .retrieve()
                .toBodilessEntity();
        return accepted();
    }

    private Credentials credentials(Clinic clinic) {
        if (clinic != null) {
            return clinicWhatsappSettingsService.findEnabledByClinic(clinic)
                    .map(settings -> new Credentials(true, settings.getPhoneNumberId(), secretCryptoService.decrypt(settings.getAccessToken())))
                    .orElseGet(this::globalCredentials);
        }
        return globalCredentials();
    }

    private Credentials globalCredentials() {
        boolean enabled = properties.enabled()
                && StringUtils.hasText(properties.phoneNumberId())
                && StringUtils.hasText(properties.accessToken());
        return new Credentials(enabled, properties.phoneNumberId(), properties.accessToken());
    }

    private ProviderMessageResponse accepted() {
        return new ProviderMessageResponse(PROVIDER, null, "ACCEPTED");
    }

    private ProviderMessageResponse simulated(String type) {
        return new ProviderMessageResponse(PROVIDER, "local-" + type + "-" + UUID.randomUUID(), "SIMULATED");
    }

    private record Credentials(boolean enabled, String phoneNumberId, String accessToken) {
    }
}
