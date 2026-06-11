package com.ringivo.integration;

import com.ringivo.config.GoogleCalendarProperties;
import com.ringivo.entity.Appointment;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Map;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class GoogleCalendarClient {
    private final GoogleCalendarProperties properties;
    private final RestClient.Builder restClientBuilder;

    public String createEvent(Appointment appointment) {
        if (!properties.enabled()) {
            return "local-google-event-" + UUID.randomUUID();
        }
        Map response = restClient().post()
                .uri("/calendars/{calendarId}/events", properties.calendarId())
                .header("Authorization", "Bearer " + properties.accessToken())
                .body(eventPayload(appointment))
                .retrieve()
                .body(Map.class);
        Object id = response == null ? null : response.get("id");
        return id == null ? null : id.toString();
    }

    public void updateEvent(Appointment appointment) {
        if (!properties.enabled() || appointment.getGoogleEventId() == null) {
            return;
        }
        restClient().put()
                .uri("/calendars/{calendarId}/events/{eventId}", properties.calendarId(), appointment.getGoogleEventId())
                .header("Authorization", "Bearer " + properties.accessToken())
                .body(eventPayload(appointment))
                .retrieve()
                .toBodilessEntity();
    }

    public void deleteEvent(String googleEventId) {
        if (!properties.enabled() || googleEventId == null) {
            return;
        }
        restClient().delete()
                .uri("/calendars/{calendarId}/events/{eventId}", properties.calendarId(), googleEventId)
                .header("Authorization", "Bearer " + properties.accessToken())
                .retrieve()
                .toBodilessEntity();
    }

    private RestClient restClient() {
        return restClientBuilder.baseUrl(properties.baseUrl()).build();
    }

    private Map<String, Object> eventPayload(Appointment appointment) {
        return Map.of(
                "summary", "Appointment: " + appointment.getPatient().getName(),
                "description", appointment.getReason() == null ? "" : appointment.getReason(),
                "start", Map.of("dateTime", appointment.getStartAt().toString()),
                "end", Map.of("dateTime", appointment.getEndAt().toString())
        );
    }
}
