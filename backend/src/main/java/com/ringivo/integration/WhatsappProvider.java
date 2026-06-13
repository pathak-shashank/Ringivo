package com.ringivo.integration;

import com.ringivo.entity.Clinic;

import java.util.List;
import java.util.Map;

public interface WhatsappProvider {
    ProviderMessageResponse sendTemplate(String to, String templateName, Map<String, String> parameters);

    ProviderMessageResponse sendTemplate(Clinic clinic, String to, String templateName, Map<String, String> parameters);

    ProviderMessageResponse sendText(String to, String text);

    ProviderMessageResponse sendText(Clinic clinic, String to, String text);

    ProviderMessageResponse sendInteractiveButtons(String to, String text, List<String> buttons);

    ProviderMessageResponse sendInteractiveButtons(Clinic clinic, String to, String text, List<String> buttons);
}
