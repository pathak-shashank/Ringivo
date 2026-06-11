package com.ringivo.integration;

import com.ringivo.config.WhatsappProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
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

    @Override
    public ProviderMessageResponse sendTemplate(String to, String templateName, Map<String, String> parameters) {
        if (!properties.enabled()) {
            return simulated("template-" + templateName);
        }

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
        send(request);
        return accepted();
    }

    @Override
    public ProviderMessageResponse sendText(String to, String text) {
        if (!properties.enabled()) {
            return simulated("text");
        }

        send(Map.of(
                "messaging_product", "whatsapp",
                "to", to,
                "type", "text",
                "text", Map.of("body", text)
        ));
        return accepted();
    }

    @Override
    public ProviderMessageResponse sendInteractiveButtons(String to, String text, List<String> buttons) {
        if (!properties.enabled()) {
            return simulated("interactive");
        }

        List<Map<String, Object>> buttonPayload = buttons.stream()
                .map(button -> Map.<String, Object>of(
                        "type", "reply",
                        "reply", Map.of("id", button.toLowerCase().replace(" ", "_"), "title", button)))
                .toList();
        send(Map.of(
                "messaging_product", "whatsapp",
                "to", to,
                "type", "interactive",
                "interactive", Map.of(
                        "type", "button",
                        "body", Map.of("text", text),
                        "action", Map.of("buttons", buttonPayload)
                )
        ));
        return accepted();
    }

    private void send(Map<String, Object> request) {
        restClientBuilder.baseUrl(properties.baseUrl()).build()
                .post()
                .uri("/{phoneNumberId}/messages", properties.phoneNumberId())
                .header("Authorization", "Bearer " + properties.accessToken())
                .body(request)
                .retrieve()
                .toBodilessEntity();
    }

    private ProviderMessageResponse accepted() {
        return new ProviderMessageResponse(PROVIDER, null, "ACCEPTED");
    }

    private ProviderMessageResponse simulated(String type) {
        return new ProviderMessageResponse(PROVIDER, "local-" + type + "-" + UUID.randomUUID(), "SIMULATED");
    }
}
