package com.ringivo.integration;

import java.util.List;
import java.util.Map;

public interface WhatsappProvider {
    ProviderMessageResponse sendTemplate(String to, String templateName, Map<String, String> parameters);

    ProviderMessageResponse sendText(String to, String text);

    ProviderMessageResponse sendInteractiveButtons(String to, String text, List<String> buttons);
}
