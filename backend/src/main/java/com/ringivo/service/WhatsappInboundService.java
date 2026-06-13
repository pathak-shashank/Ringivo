package com.ringivo.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.ringivo.config.MessageProperties;
import com.ringivo.dto.MessageResponse;
import com.ringivo.dto.WhatsappWebhookPayload;
import com.ringivo.entity.Clinic;
import com.ringivo.entity.ClinicSettings;
import com.ringivo.entity.ConversationType;
import com.ringivo.entity.MissedCall;
import com.ringivo.entity.MissedCallEvent;
import com.ringivo.entity.MissedCallStatus;
import com.ringivo.integration.WhatsappProvider;
import com.ringivo.repository.ClinicSettingsRepository;
import com.ringivo.repository.MissedCallEventRepository;
import com.ringivo.repository.MissedCallRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.OffsetDateTime;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class WhatsappInboundService {
    private static final String BOOK_APPOINTMENT = "book_appointment";
    private static final String TALK_TO_RECEPTIONIST = "talk_to_receptionist";
    private static final String CLINIC_TIMINGS = "clinic_timings";

    private final MissedCallRepository missedCallRepository;
    private final MissedCallEventRepository missedCallEventRepository;
    private final ClinicSettingsRepository clinicSettingsRepository;
    private final WhatsappProvider whatsappProvider;
    private final MessageProperties messageProperties;
    private final ConversationService conversationService;
    private final ClinicWhatsappSettingsService clinicWhatsappSettingsService;

    @Transactional
    public MessageResponse handleIncoming(WhatsappWebhookPayload payload) {
        Optional<IncomingWhatsappMessage> incomingMessage = extractMessage(payload);
        if (incomingMessage.isEmpty()) {
            log.debug("Ignoring WhatsApp webhook without an incoming message");
            return new MessageResponse("WhatsApp webhook ignored");
        }

        IncomingWhatsappMessage message = incomingMessage.get();
        if (!StringUtils.hasText(message.from())) {
            log.debug("Ignoring WhatsApp webhook with missing sender number");
            return new MessageResponse("WhatsApp webhook ignored");
        }

        Optional<MissedCall> existingMissedCall = findLatestMissedCall(message.from());
        Clinic clinic = existingMissedCall.map(MissedCall::getClinic)
                .or(() -> findClinicByWhatsappIdentity(message.businessPhoneNumberId(), message.businessPhoneNumber()))
                .orElse(null);

        String action = normalizeAction(message.buttonId(), message.buttonTitle(), message.text());
        MissedCall missedCall = existingMissedCall
                .orElseGet(() -> clinic == null ? null : createDirectWhatsappRecord(message, clinic, payload.toString()));

        if ("unrecognized".equals(action)) {
            if (clinic != null) {
                whatsappProvider.sendInteractiveButtons(
                        clinic,
                        message.from(),
                        messageProperties.missedCallText(),
                        messageProperties.missedCallButtons()
                );
                conversationService.recordWhatsappInbound(
                        clinic,
                        null,
                        message.from(),
                        message.displayText(),
                        messageProperties.missedCallText(),
                        conversationType(existingMissedCall.isPresent()),
                        existingMissedCall.isPresent() ? "missed_call_recovery" : "whatsapp_direct"
                );
            }
            if (missedCall != null) {
                missedCall.setStatus(MissedCallStatus.WHATSAPP_SENT);
                missedCall.setWhatsappTriggeredAt(OffsetDateTime.now());
                addEvent(missedCall, "WHATSAPP_INTERACTIVE_SENT", "{\"source\":\"direct_whatsapp\"}");
                missedCallRepository.save(missedCall);
            } else if (clinic == null) {
                log.warn("Ignoring WhatsApp message from {} - no clinic found for {}", message.from(), message.businessPhoneNumber());
            }
            return new MessageResponse("WhatsApp recovery options sent");
        }

        if (missedCall != null) {
            applyMissedCallAction(missedCall, action, payload.toString());
        } else {
            log.warn("Processed WhatsApp action {} from {}, but no clinic matched business number {}", action, message.from(), message.businessPhoneNumber());
        }
        String responseText = responseText(action, clinic);
        if (StringUtils.hasText(responseText)) {
            whatsappProvider.sendText(clinic, message.from(), responseText);
        }
        if (clinic != null) {
            conversationService.recordWhatsappInbound(
                    clinic,
                    missedCall == null ? null : missedCall.getPatientName(),
                    message.from(),
                    message.displayText(),
                    responseText,
                    conversationType(existingMissedCall.isPresent()),
                    existingMissedCall.isPresent() ? "missed_call_recovery" : "whatsapp_booking"
            );
        }

        log.info("Processed incoming WhatsApp message from {} with action {}", message.from(), action);
        return new MessageResponse("WhatsApp message processed");
    }

    private Optional<IncomingWhatsappMessage> extractMessage(WhatsappWebhookPayload payload) {
        Optional<IncomingWhatsappMessage> metaMessage = extractMetaCloudMessage(payload);
        if (metaMessage.isPresent()) {
            return metaMessage;
        }
        return Optional.empty();
    }

    private Optional<IncomingWhatsappMessage> extractMetaCloudMessage(WhatsappWebhookPayload payload) {
        if (payload.entry() == null) {
            return Optional.empty();
        }

        for (WhatsappWebhookPayload.Entry entry : payload.entry()) {
            if (entry.changes() == null) continue;
            for (WhatsappWebhookPayload.Change change : entry.changes()) {
                WhatsappWebhookPayload.Value value = change.value();
                if (value == null || value.messages() == null || value.messages().isEmpty()) {
                    continue;
                }

                WhatsappWebhookPayload.Message message = value.messages().get(0);
                String from = message.from();
                String messageId = message.id();
                String businessPhoneNumber = value.metadata() != null ? value.metadata().display_phone_number() : null;
                String businessPhoneNumberId = value.metadata() != null ? value.metadata().phone_number_id() : null;
                
                String buttonId = null;
                String buttonTitle = null;
                if (message.interactive() != null) {
                    if (message.interactive().button_reply() != null) {
                        buttonId = message.interactive().button_reply().id();
                        buttonTitle = message.interactive().button_reply().title();
                    } else if (message.interactive().list_reply() != null) {
                        buttonId = message.interactive().list_reply().id();
                        buttonTitle = message.interactive().list_reply().title();
                    }
                } else if (message.button() != null) {
                    buttonId = message.button().payload();
                    buttonTitle = message.button().text();
                }

                String body = message.text() != null ? message.text().body() : null;

                return Optional.of(new IncomingWhatsappMessage(from, businessPhoneNumber, businessPhoneNumberId, messageId, buttonId, buttonTitle, body));
            }
        }

        return Optional.empty();
    }

    private Optional<MissedCall> findLatestMissedCall(String from) {
        for (String candidate : phoneCandidates(from)) {
            Optional<MissedCall> missedCall = missedCallRepository.findTopByPatientMobileOrderByReceivedAtDesc(candidate);
            if (missedCall.isPresent()) {
                return missedCall;
            }
        }
        return Optional.empty();
    }

    private Optional<Clinic> findClinicByWhatsappIdentity(String phoneNumberId, String number) {
        Optional<Clinic> byPhoneNumberId = clinicWhatsappSettingsService.findClinicByPhoneNumberId(phoneNumberId);
        if (byPhoneNumberId.isPresent()) {
            return byPhoneNumberId;
        }
        if (!StringUtils.hasText(number)) {
            return Optional.empty();
        }
        for (String candidate : phoneCandidates(number)) {
            Optional<Clinic> clinic = clinicWhatsappSettingsService.findClinicByWhatsappNumber(candidate);
            if (clinic.isPresent()) {
                return clinic;
            }
        }
        return Optional.empty();
    }

    private String[] phoneCandidates(String value) {
        String digits = value == null ? "" : value.replaceAll("[^0-9]", "");
        if (!StringUtils.hasText(digits)) {
            return new String[] {value};
        }
        return new String[] {value, digits, "+" + digits};
    }

    private void applyMissedCallAction(MissedCall missedCall, String action, String payload) {
        if (BOOK_APPOINTMENT.equals(action)) {
            missedCall.setStatus(MissedCallStatus.BOOKING_PENDING);
        } else if (TALK_TO_RECEPTIONIST.equals(action)) {
            missedCall.setStatus(MissedCallStatus.CALLBACK_REQUESTED);
        }

        addEvent(missedCall, "WHATSAPP_INBOUND_" + action.toUpperCase(Locale.ROOT), payload);
        missedCallRepository.save(missedCall);
    }

    private MissedCall createDirectWhatsappRecord(IncomingWhatsappMessage message, Clinic clinic, String payload) {
        MissedCall missedCall = new MissedCall();
        missedCall.setClinic(clinic);
        missedCall.setPatientMobile(message.from());
        missedCall.setCallSid(directWhatsappCallSid(message));
        missedCall.setReceivedAt(OffsetDateTime.now());
        missedCall.setStatus(MissedCallStatus.NEW);
        missedCall.setRecovered(false);
        MissedCall saved = missedCallRepository.save(missedCall);
        addEvent(saved, "WHATSAPP_DIRECT_MESSAGE_RECEIVED", payload);
        return saved;
    }

    private String directWhatsappCallSid(IncomingWhatsappMessage message) {
        String id = StringUtils.hasText(message.messageId()) ? message.messageId() : UUID.randomUUID().toString();
        String sanitized = id.replaceAll("[^A-Za-z0-9_-]", "");
        String callSid = "whatsapp-" + sanitized;
        return callSid.length() <= 120 ? callSid : callSid.substring(0, 120);
    }

    private String responseText(String action, Clinic clinic) {
        return switch (action) {
            case BOOK_APPOINTMENT -> "Thanks. Please share your preferred appointment date and time. The clinic team will confirm availability shortly.";
            case TALK_TO_RECEPTIONIST -> "Thanks. The receptionist has been notified and will call you back shortly.";
            case CLINIC_TIMINGS -> clinicTimingsText(clinic);
            default -> "Thanks for your message. Please choose Book Appointment, Talk To Receptionist, or Clinic Timings so we can help you faster.";
        };
    }

    private ConversationType conversationType(boolean fromMissedCall) {
        return fromMissedCall ? ConversationType.MISSED_CALL : ConversationType.WHATSAPP;
    }

    private String clinicTimingsText(Clinic clinic) {
        if (clinic == null) {
            return "Clinic timings are currently unavailable. The clinic team will get back to you shortly.";
        }

        Optional<ClinicSettings> settings = clinicSettingsRepository.findByClinicId(clinic.getId());
        if (settings.isEmpty()) {
            return "Clinic timings are currently unavailable. The clinic team will get back to you shortly.";
        }

        ClinicSettings clinicSettings = settings.get();
        return "Clinic timings: " + clinicSettings.getWorkingHoursStart() + " to " + clinicSettings.getWorkingHoursEnd() + ".";
    }

    private String normalizeAction(String buttonId, String buttonTitle, String text) {
        String value = firstNonBlank(buttonId, buttonTitle, text).toLowerCase(Locale.ROOT).trim();
        value = value.replaceAll("[^a-z0-9]+", "_").replaceAll("^_+|_+$", "");

        return switch (value) {
            case "book_appointment", "book", "appointment", "1" -> BOOK_APPOINTMENT;
            case "talk_to_receptionist", "talk_receptionist", "receptionist", "talk", "2" -> TALK_TO_RECEPTIONIST;
            case "clinic_timings", "clinic_timing", "timings", "timing", "hours", "clinic_hours", "3" -> CLINIC_TIMINGS;
            default -> "unrecognized";
        };
    }

    private String firstNonBlank(String... values) {
        for (String value : values) {
            if (StringUtils.hasText(value)) {
                return value;
            }
        }
        return "";
    }

    private String firstText(JsonNode node, String... fieldNames) {
        for (String fieldName : fieldNames) {
            String value = text(node, fieldName);
            if (StringUtils.hasText(value)) {
                return value;
            }
        }
        return null;
    }

    private String text(JsonNode node, String fieldName) {
        JsonNode value = node.path(fieldName);
        return value.isMissingNode() || value.isNull() ? null : value.asText();
    }

    private void addEvent(MissedCall missedCall, String eventType, String payload) {
        MissedCallEvent event = new MissedCallEvent();
        event.setMissedCall(missedCall);
        event.setEventType(eventType);
        event.setEventAt(OffsetDateTime.now());
        event.setPayload(payload);
        missedCallEventRepository.save(event);
    }

    private record IncomingWhatsappMessage(
            String from,
            String businessPhoneNumber,
            String businessPhoneNumberId,
            String messageId,
            String buttonId,
            String buttonTitle,
            String text
    ) {
        String displayText() {
            return firstNonBlankValue(buttonTitle, text, buttonId);
        }

        private static String firstNonBlankValue(String... values) {
            for (String value : values) {
                if (StringUtils.hasText(value)) {
                    return value;
                }
            }
            return "";
        }
    }
}
