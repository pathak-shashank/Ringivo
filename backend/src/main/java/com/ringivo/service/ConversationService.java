package com.ringivo.service;

import com.ringivo.dto.ConversationMessageResponse;
import com.ringivo.dto.ConversationResponse;
import com.ringivo.dto.ConversationSummaryResponse;
import com.ringivo.dto.PageResponse;
import com.ringivo.dto.PatientConversationHistoryResponse;
import com.ringivo.dto.PatientTimelineItemResponse;
import com.ringivo.dto.SendMessageRequest;
import com.ringivo.entity.Appointment;
import com.ringivo.entity.AppointmentStatus;
import com.ringivo.entity.Clinic;
import com.ringivo.entity.Conversation;
import com.ringivo.entity.ConversationAssignment;
import com.ringivo.entity.ConversationMessage;
import com.ringivo.entity.ConversationStatus;
import com.ringivo.entity.ConversationType;
import com.ringivo.entity.MessageType;
import com.ringivo.entity.Patient;
import com.ringivo.entity.SenderType;
import com.ringivo.entity.UserAccount;
import com.ringivo.exception.ResourceNotFoundException;
import com.ringivo.integration.WhatsappProvider;
import com.ringivo.mapper.ConversationMapper;
import com.ringivo.repository.AppointmentRepository;
import com.ringivo.repository.ConversationAssignmentRepository;
import com.ringivo.repository.ConversationMessageRepository;
import com.ringivo.repository.ConversationRepository;
import com.ringivo.repository.MissedCallRepository;
import com.ringivo.repository.UserAccountRepository;
import com.ringivo.util.TenantContext;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ConversationService {
    private final TenantService tenantService;
    private final ConversationRepository conversationRepository;
    private final ConversationMessageRepository conversationMessageRepository;
    private final ConversationAssignmentRepository conversationAssignmentRepository;
    private final UserAccountRepository userAccountRepository;
    private final AppointmentRepository appointmentRepository;
    private final MissedCallRepository missedCallRepository;
    private final PatientService patientService;
    private final ConversationMapper conversationMapper;
    private final WhatsappProvider whatsappProvider;

    @Transactional(readOnly = true)
    public PageResponse<ConversationResponse> listConversations(ConversationStatus status, ConversationType conversationType, boolean unreadOnly, String search, Pageable pageable) {
        UUID clinicId = tenantService.currentClinicId();
        Specification<Conversation> spec = (root, cq, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("clinic").get("id"), clinicId));
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (conversationType != null) {
                predicates.add(cb.equal(root.get("conversationType"), conversationType));
            }
            if (unreadOnly) {
                predicates.add(cb.greaterThan(root.get("unreadCount"), 0));
            }
            if (StringUtils.hasText(search)) {
                String like = "%" + search.toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("patient").get("name")), like),
                        cb.like(root.get("patient").get("mobile"), "%" + search + "%")
                ));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
        return PageResponse.from(conversationRepository.findAll(spec, pageable)
                .map(conversationMapper::toResponse));
    }

    @Transactional(readOnly = true)
    public ConversationResponse getConversation(UUID id) {
        return conversationMapper.toResponse(getEntity(id));
    }

    @Transactional(readOnly = true)
    public PageResponse<ConversationMessageResponse> getMessages(UUID conversationId, Pageable pageable) {
        // Ensure conversation belongs to clinic
        getEntity(conversationId);
        return PageResponse.from(conversationMessageRepository.findByConversationIdOrderByCreatedAtDesc(conversationId, pageable)
                .map(conversationMapper::toMessageResponse));
    }

    @Transactional
    public ConversationMessageResponse sendMessage(UUID conversationId, SendMessageRequest request) {
        Conversation conversation = getEntity(conversationId);
        UserAccount currentUser = userAccountRepository.findByEmailIgnoreCase(TenantContext.userEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        ConversationMessage message = addMessage(conversation, SenderType.USER, currentUser.getId().toString(), request.message(), MessageType.TEXT, false);

        // Integration (Future-ready)
        whatsappProvider.sendText(conversation.getClinic(), conversation.getPatient().getMobile(), request.message());

        return conversationMapper.toMessageResponse(message);
    }

    @Transactional
    public void assignConversation(UUID conversationId, UUID userId) {
        Conversation conversation = getEntity(conversationId);
        UserAccount user = userAccountRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (!user.getClinic().getId().equals(conversation.getClinic().getId())) {
            throw new ResourceNotFoundException("User not found in this clinic");
        }

        conversation.setAssignedUser(user);
        conversation.setStatus(ConversationStatus.ASSIGNED);
        conversationRepository.save(conversation);

        ConversationAssignment assignment = new ConversationAssignment();
        assignment.setConversation(conversation);
        assignment.setAssignedTo(user);
        assignment.setAssignedAt(Instant.now());
        conversationAssignmentRepository.save(assignment);
    }

    @Transactional
    public void closeConversation(UUID conversationId) {
        Conversation conversation = getEntity(conversationId);
        conversation.setStatus(ConversationStatus.CLOSED);
        conversationRepository.save(conversation);
        addSystemMessage(conversation, "Conversation closed.");
    }

    @Transactional
    public void reopenConversation(UUID conversationId) {
        Conversation conversation = getEntity(conversationId);
        conversation.setStatus(conversation.getAssignedUser() != null ? ConversationStatus.ASSIGNED : ConversationStatus.OPEN);
        conversationRepository.save(conversation);
        addSystemMessage(conversation, "Conversation started.");
    }

    @Transactional
    public void markAsRead(UUID conversationId) {
        Conversation conversation = getEntity(conversationId);
        conversation.setUnreadCount(0);
        conversationRepository.save(conversation);
    }

    @Transactional
    public Conversation getOrCreateConversation(Patient patient) {
        return getOrCreateConversation(patient, ConversationType.WHATSAPP, "whatsapp");
    }

    @Transactional
    public Conversation getOrCreateConversation(Patient patient, ConversationType conversationType, String source) {
        return conversationRepository.findByClinicIdAndPatientId(patient.getClinic().getId(), patient.getId())
                .map(conversation -> {
                    if (conversation.getConversationType() == null || conversationType != ConversationType.WHATSAPP) {
                        conversation.setConversationType(conversationType);
                    }
                    if (conversation.getSource() == null || conversation.getSource().isBlank() || source != null && !source.isBlank()) {
                        conversation.setSource(source);
                    }
                    if (conversation.getStatus() == ConversationStatus.CLOSED) {
                        conversation.setStatus(ConversationStatus.OPEN);
                    }
                    return conversation;
                })
                .orElseGet(() -> {
                    Conversation conversation = new Conversation();
                    conversation.setClinic(patient.getClinic());
                    conversation.setPatient(patient);
                    conversation.setStatus(ConversationStatus.OPEN);
                    conversation.setConversationType(conversationType);
                    conversation.setSource(source);
                    conversation.setUnreadCount(0);
                    return conversationRepository.save(conversation);
                });
    }

    @Transactional
    public void handleInboundMessage(Patient patient, String text, String aiClassification, Double aiConfidence) {
        Conversation conversation = getOrCreateConversation(patient, ConversationType.WHATSAPP, "whatsapp_inbound");

        ConversationMessage message = addMessage(conversation, SenderType.PATIENT, patient.getId().toString(), text, MessageType.TEXT, true);
        message.setAiClassification(aiClassification);
        message.setAiConfidence(aiConfidence);
        conversationMessageRepository.save(message);
        
        if (aiConfidence != null && aiConfidence < 0.7) { // Example threshold
            conversation.setAiEscalated(true);
            if (conversation.getStatus() == ConversationStatus.CLOSED) {
                conversation.setStatus(ConversationStatus.OPEN);
            }
        }
        
        conversationRepository.save(conversation);
        
        // TODO: Trigger notification
    }

    @Transactional
    public ConversationResponse getOrCreateConversationForPatient(UUID patientId, ConversationType type, String source) {
        Patient patient = patientService.getEntity(patientId);
        return conversationMapper.toResponse(getOrCreateConversation(patient, type == null ? ConversationType.WHATSAPP : type, source));
    }

    @Transactional(readOnly = true)
    public PageResponse<ConversationResponse> getPatientConversations(UUID patientId, Pageable pageable) {
        UUID clinicId = tenantService.currentClinicId();
        patientService.getEntityForClinic(patientId, clinicId);
        return PageResponse.from(conversationRepository.findByClinicIdAndPatientId(clinicId, patientId, pageable)
                .map(conversationMapper::toResponse));
    }

    @Transactional(readOnly = true)
    public PatientConversationHistoryResponse getPatientConversationHistory(UUID patientId) {
        UUID clinicId = tenantService.currentClinicId();
        patientService.getEntityForClinic(patientId, clinicId);
        Conversation conversation = conversationRepository.findByClinicIdAndPatientId(clinicId, patientId).orElse(null);
        if (conversation == null) {
            return new PatientConversationHistoryResponse(0, null, null, null);
        }
        Instant lastDate = conversation.getLastMessageTime() != null ? conversation.getLastMessageTime() : conversation.getLastMessageAt();
        return new PatientConversationHistoryResponse(
                conversationRepository.countByClinicIdAndPatientId(clinicId, patientId),
                lastDate,
                conversation.getLastMessage(),
                conversation.getStatus()
        );
    }

    @Transactional(readOnly = true)
    public List<PatientTimelineItemResponse> getPatientTimeline(UUID patientId) {
        UUID clinicId = tenantService.currentClinicId();
        Patient patient = patientService.getEntityForClinic(patientId, clinicId);
        List<PatientTimelineItemResponse> timeline = new ArrayList<>();

        appointmentRepository.findTop50ByPatientIdAndClinicIdOrderByStartAtDesc(patientId, clinicId).forEach(appointment -> {
            String type = switch (appointment.getStatus()) {
                case CANCELLED -> "APPOINTMENT_CANCELLED";
                case CONFIRMED -> "APPOINTMENT_CONFIRMED";
                default -> "APPOINTMENT_BOOKED";
            };
            timeline.add(new PatientTimelineItemResponse(
                    type,
                    appointmentTitle(appointment.getStatus()),
                    appointment.getReason(),
                    appointment.getStartAt().toInstant()
            ));
        });

        missedCallRepository.findTop50ByClinicIdAndPatientMobileOrderByReceivedAtDesc(clinicId, patient.getMobile()).forEach(call ->
                timeline.add(new PatientTimelineItemResponse(
                        "MISSED_CALL",
                        "Missed call",
                        call.getStatus().name(),
                        call.getReceivedAt().toInstant()
                )));

        conversationMessageRepository.findTop50ByConversation_Patient_IdAndConversation_Clinic_IdOrderByCreatedAtDesc(patientId, clinicId).forEach(message -> {
            String type = message.getSenderType() == SenderType.SYSTEM
                    ? systemTimelineType(message.getMessage())
                    : "WHATSAPP_MESSAGE";
            timeline.add(new PatientTimelineItemResponse(
                    type,
                    message.getSenderType() == SenderType.SYSTEM ? message.getMessage() : "WhatsApp message",
                    message.getSenderType() == SenderType.SYSTEM ? null : message.getMessage(),
                    message.getCreatedAt()
            ));
        });

        return timeline.stream()
                .sorted(Comparator.comparing(PatientTimelineItemResponse::occurredAt).reversed())
                .limit(100)
                .toList();
    }

    @Transactional
    public ConversationMessageResponse addSystemMessage(UUID conversationId, String text) {
        Conversation conversation = getEntity(conversationId);
        return conversationMapper.toMessageResponse(addSystemMessage(conversation, text));
    }

    @Transactional
    public void recordMissedCallStarted(Clinic clinic, String patientName, String patientMobile) {
        Patient patient = patientService.findOrCreateForCommunication(clinic, patientName, patientMobile);
        Conversation conversation = getOrCreateConversation(patient, ConversationType.MISSED_CALL, "missed_call");
        addSystemMessage(conversation, "Missed call detected.");
    }

    @Transactional
    public void recordWhatsappRecoverySent(Clinic clinic, String patientName, String patientMobile) {
        Patient patient = patientService.findOrCreateForCommunication(clinic, patientName, patientMobile);
        Conversation conversation = getOrCreateConversation(patient, ConversationType.MISSED_CALL, "missed_call_recovery");
        addSystemMessage(conversation, "WhatsApp recovery message sent.");
        addBotMessage(conversation, "Sorry we missed your call. We are here to help you.");
    }

    @Transactional
    public void recordWhatsappInbound(Clinic clinic, String patientName, String patientMobile, String patientMessage, String botResponse, ConversationType type, String source) {
        Patient patient = patientService.findOrCreateForCommunication(clinic, patientName, patientMobile);
        Conversation conversation = getOrCreateConversation(patient, type, source);
        if (patientMessage != null && !patientMessage.isBlank()) {
            addMessage(conversation, SenderType.PATIENT, patient.getId().toString(), patientMessage, MessageType.TEXT, true);
        }
        if (botResponse != null && !botResponse.isBlank()) {
            addBotMessage(conversation, botResponse);
        }
    }

    @Transactional
    public void recordSimulatorBooking(Appointment appointment) {
        Conversation conversation = getOrCreateConversation(appointment.getPatient(), ConversationType.BOOKING_SIMULATOR, "booking_simulator");
        addMessage(conversation, SenderType.PATIENT, appointment.getPatient().getId().toString(), "I want to book an appointment", MessageType.TEXT, true);
        addBotMessage(conversation, "Choose date");
        addMessage(conversation, SenderType.PATIENT, appointment.getPatient().getId().toString(), formatDate(appointment), MessageType.TEXT, true);
        addBotMessage(conversation, "Choose slot");
        addMessage(conversation, SenderType.PATIENT, appointment.getPatient().getId().toString(), formatTime(appointment), MessageType.TEXT, true);
        addBotMessage(conversation, "Appointment confirmed");
        addSystemMessage(conversation, "Appointment booked for " + formatAppointmentTime(appointment) + ".");
    }

    @Transactional
    public void recordAppointmentCreated(Appointment appointment) {
        Conversation conversation = getOrCreateConversation(appointment.getPatient(), ConversationType.SYSTEM, "appointment");
        addSystemMessage(conversation, "Appointment booked for " + formatAppointmentTime(appointment) + ".");
    }

    @Transactional
    public void recordAppointmentStatusChanged(Appointment appointment, AppointmentStatus previousStatus) {
        String message;
        if (appointment.getStatus() == AppointmentStatus.CANCELLED) {
            message = "Appointment cancelled.";
        } else if (appointment.getStatus() == AppointmentStatus.CONFIRMED) {
            message = "Appointment confirmed.";
        } else {
            message = "Appointment status changed to " + appointment.getStatus() + ".";
        }
        Conversation conversation = getOrCreateConversation(appointment.getPatient(), ConversationType.SYSTEM, "appointment");
        addSystemMessage(conversation, message);
    }

    @Transactional
    public void recordAppointmentRescheduled(Appointment appointment) {
        Conversation conversation = getOrCreateConversation(appointment.getPatient(), ConversationType.SYSTEM, "appointment");
        addSystemMessage(conversation, "Appointment rescheduled to " + formatAppointmentTime(appointment) + ".");
    }

    @Transactional(readOnly = true)
    public ConversationSummaryResponse getSummary() {
        UUID clinicId = tenantService.currentClinicId();
        return new ConversationSummaryResponse(
                conversationRepository.countByClinicIdAndUnreadCountGreaterThan(clinicId, 0),
                conversationRepository.countByClinicIdAndAiEscalatedTrueAndStatusNot(clinicId, ConversationStatus.CLOSED)
        );
    }

    private Conversation getEntity(UUID id) {
        return conversationRepository.findByIdAndClinicId(id, tenantService.currentClinicId())
                .orElseThrow(() -> new ResourceNotFoundException("Conversation not found"));
    }

    private ConversationMessage addSystemMessage(Conversation conversation, String text) {
        return addMessage(conversation, SenderType.SYSTEM, null, text, MessageType.SYSTEM, false);
    }

    private ConversationMessage addBotMessage(Conversation conversation, String text) {
        return addMessage(conversation, SenderType.BOT, "ringivo-bot", text, MessageType.TEXT, false);
    }

    private ConversationMessage addMessage(Conversation conversation, SenderType senderType, String senderId, String text, MessageType messageType, boolean incrementUnread) {
        ConversationMessage message = new ConversationMessage();
        message.setConversation(conversation);
        message.setSenderType(senderType);
        message.setSenderId(senderId);
        message.setMessage(text);
        message.setMessageType(messageType);
        conversationMessageRepository.save(message);

        Instant now = Instant.now();
        conversation.setLastMessage(text);
        conversation.setLastMessageAt(now);
        conversation.setLastMessageTime(now);
        if (incrementUnread) {
            conversation.setUnreadCount(conversation.getUnreadCount() + 1);
        }
        conversationRepository.save(conversation);
        return message;
    }

    private String appointmentTitle(AppointmentStatus status) {
        return switch (status) {
            case CANCELLED -> "Appointment cancelled";
            case CONFIRMED -> "Appointment confirmed";
            case COMPLETED -> "Appointment completed";
            default -> "Appointment booked";
        };
    }

    private String systemTimelineType(String message) {
        String value = message.toLowerCase();
        if (value.contains("rescheduled")) return "APPOINTMENT_RESCHEDULED";
        if (value.contains("cancelled")) return "APPOINTMENT_CANCELLED";
        if (value.contains("missed call")) return "MISSED_CALL";
        if (value.contains("conversation closed")) return "CONVERSATION_CLOSED";
        if (value.contains("conversation started")) return "CONVERSATION_STARTED";
        return "SYSTEM";
    }

    private String formatAppointmentTime(Appointment appointment) {
        ZoneId zone = ZoneId.of(appointment.getClinic().getTimezone());
        return appointment.getStartAt().atZoneSameInstant(zone).format(DateTimeFormatter.ofPattern("d MMM yyyy 'at' h:mm a"));
    }

    private String formatDate(Appointment appointment) {
        ZoneId zone = ZoneId.of(appointment.getClinic().getTimezone());
        return appointment.getStartAt().atZoneSameInstant(zone).format(DateTimeFormatter.ofPattern("d MMM yyyy"));
    }

    private String formatTime(Appointment appointment) {
        ZoneId zone = ZoneId.of(appointment.getClinic().getTimezone());
        return appointment.getStartAt().atZoneSameInstant(zone).format(DateTimeFormatter.ofPattern("h:mm a"));
    }
}
