package com.ringivo.integration;

import java.util.Map;

public interface TelephonyProvider {
    ProviderCallResponse createCall(String to, String from, String flowUrl);

    ProviderCallResponse fetchCallStatus(String callSid);

    Map<String, Object> processWebhook(Map<String, Object> payload);
}
