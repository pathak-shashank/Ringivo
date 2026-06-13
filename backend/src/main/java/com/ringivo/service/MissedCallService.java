package com.ringivo.service;

import com.ringivo.config.MessageProperties;
import com.ringivo.dto.MissedCallEventResponse;
import com.ringivo.dto.MissedCallResponse;
import com.ringivo.dto.MissedCallWebhookRequest;
import com.ringivo.dto.PageResponse;
import com.ringivo.entity.Clinic;
import com.ringivo.entity.MissedCall;
import com.ringivo.entity.MissedCallEvent;
import com.ringivo.entity.MissedCallStatus;
import com.ringivo.exception.ResourceNotFoundException;
import com.ringivo.integration.ProviderMessageResponse;
import com.ringivo.integration.WhatsappProvider;
import com.ringivo.mapper.MissedCallMapper;
import com.ringivo.repository.MissedCallEventRepository;
import com.ringivo.repository.MissedCallRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MissedCallService {
    private final TenantService tenantService;
    private final MissedCallRepository missedCallRepository;
    private final MissedCallEventRepository missedCallEventRepository;
    private final MissedCallMapper missedCallMapper;
    private final WhatsappProvider whatsappProvider;
    private final MessageProperties messageProperties;
    private final ConversationService conversationService;

    @Transactional
    public MissedCallResponse recordMissedCall(MissedCallWebhookRequest request) {
        Clinic clinic = tenantService.clinic(request.clinicId());
        MissedCall missedCall = new MissedCall();
        missedCall.setClinic(clinic);
        missedCall.setPatientMobile(request.patientMobile());
        missedCall.setPatientName(request.patientName());
        missedCall.setCallSid(request.callSid());
        missedCall.setReceivedAt(request.receivedAt() == null ? OffsetDateTime.now() : request.receivedAt());
        missedCall.setStatus(MissedCallStatus.NEW);
        missedCall.setRecovered(false);
        MissedCall saved = missedCallRepository.save(missedCall);
        addEvent(saved, "MISSED_CALL_RECEIVED", request.payload() == null ? "{}" : request.payload());
        conversationService.recordMissedCallStarted(clinic, saved.getPatientName(), saved.getPatientMobile());

        ProviderMessageResponse providerResponse = whatsappProvider.sendInteractiveButtons(
                clinic,
                saved.getPatientMobile(),
                messageProperties.missedCallText(),
                messageProperties.missedCallButtons()
        );
        saved.setStatus(MissedCallStatus.WHATSAPP_SENT);
        saved.setWhatsappTriggeredAt(OffsetDateTime.now());
        addEvent(saved, "WHATSAPP_INTERACTIVE_SENT", providerResponse.toString());
        conversationService.recordWhatsappRecoverySent(clinic, saved.getPatientName(), saved.getPatientMobile());
        return missedCallMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public PageResponse<MissedCallResponse> list(String patientMobile, Pageable pageable) {
        if (patientMobile != null) {
            return PageResponse.from(missedCallRepository.findByClinicIdAndPatientMobile(tenantService.currentClinicId(), patientMobile, pageable)
                    .map(missedCallMapper::toResponse));
        }
        return PageResponse.from(missedCallRepository.findByClinicId(tenantService.currentClinicId(), pageable)
                .map(missedCallMapper::toResponse));
    }

    @Transactional(readOnly = true)
    public java.util.List<MissedCallEventResponse> events(UUID missedCallId) {
        MissedCall missedCall = missedCallRepository.findByIdAndClinicId(missedCallId, tenantService.currentClinicId())
                .orElseThrow(() -> new ResourceNotFoundException("Missed call not found"));
        return missedCallEventRepository.findByMissedCallIdOrderByEventAtAsc(missedCall.getId()).stream()
                .map(missedCallMapper::toResponse)
                .toList();
    }

    @Transactional
    public MissedCallResponse markRecovered(UUID id) {
        MissedCall missedCall = missedCallRepository.findByIdAndClinicId(id, tenantService.currentClinicId())
                .orElseThrow(() -> new ResourceNotFoundException("Missed call not found"));
        missedCall.setRecovered(true);
        missedCall.setStatus(MissedCallStatus.RECOVERED);
        addEvent(missedCall, "RECOVERED", "{\"source\":\"manual\"}");
        conversationService.recordWhatsappInbound(
                missedCall.getClinic(),
                missedCall.getPatientName(),
                missedCall.getPatientMobile(),
                null,
                "Appointment booked.",
                com.ringivo.entity.ConversationType.MISSED_CALL,
                "missed_call_recovery"
        );
        return missedCallMapper.toResponse(missedCall);
    }

    @Transactional
    public MissedCallResponse simulateCallbackRequest(String patientName, String patientMobile) {
        Clinic clinic = tenantService.clinic(tenantService.currentClinicId());
        MissedCall missedCall = new MissedCall();
        missedCall.setClinic(clinic);
        missedCall.setPatientMobile(patientMobile);
        missedCall.setPatientName(patientName);
        missedCall.setCallSid("sim-" + UUID.randomUUID().toString().substring(0, 8));
        missedCall.setReceivedAt(OffsetDateTime.now());
        missedCall.setStatus(MissedCallStatus.CALLBACK_REQUESTED);
        missedCall.setRecovered(false);
        MissedCall saved = missedCallRepository.save(missedCall);
        addEvent(saved, "SIMULATED_CALLBACK_REQUEST", "{\"source\":\"booking_simulator\"}");
        conversationService.recordWhatsappInbound(
                clinic,
                patientName,
                patientMobile,
                "Need appointment tomorrow.",
                "Our receptionist will call you back shortly.",
                com.ringivo.entity.ConversationType.BOOKING_SIMULATOR,
                "booking_simulator_callback"
        );
        return missedCallMapper.toResponse(saved);
    }

    private void addEvent(MissedCall missedCall, String eventType, String payload) {
        MissedCallEvent event = new MissedCallEvent();
        event.setMissedCall(missedCall);
        event.setEventType(eventType);
        event.setEventAt(OffsetDateTime.now());
        event.setPayload(payload);
        missedCallEventRepository.save(event);
    }
}
