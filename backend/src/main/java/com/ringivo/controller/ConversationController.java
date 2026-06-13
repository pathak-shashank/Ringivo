package com.ringivo.controller;

import com.ringivo.dto.AssignConversationRequest;
import com.ringivo.dto.ConversationMessageResponse;
import com.ringivo.dto.ConversationResponse;
import com.ringivo.dto.ConversationSummaryResponse;
import com.ringivo.dto.PageResponse;
import com.ringivo.dto.PatientConversationHistoryResponse;
import com.ringivo.dto.PatientTimelineItemResponse;
import com.ringivo.dto.SendMessageRequest;
import com.ringivo.dto.SystemMessageRequest;
import com.ringivo.entity.ConversationStatus;
import com.ringivo.entity.ConversationType;
import com.ringivo.service.ConversationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/conversations")
@RequiredArgsConstructor
public class ConversationController {
    private final ConversationService conversationService;

    @GetMapping
    @PreAuthorize("hasAnyRole('CLINIC_ADMIN', 'RECEPTIONIST', 'SUPER_ADMIN')")
    public PageResponse<ConversationResponse> list(
            @RequestParam(required = false) ConversationStatus status,
            @RequestParam(required = false) ConversationType conversationType,
            @RequestParam(defaultValue = "false") boolean unreadOnly,
            @RequestParam(required = false) String search,
            @PageableDefault(size = 20) Pageable pageable) {
        return conversationService.listConversations(status, conversationType, unreadOnly, search, pageable);
    }

    @GetMapping("/patient/{patientId}")
    @PreAuthorize("hasAnyRole('CLINIC_ADMIN', 'RECEPTIONIST', 'SUPER_ADMIN')")
    public ConversationResponse getOrCreateByPatient(
            @PathVariable UUID patientId,
            @RequestParam(required = false) ConversationType type,
            @RequestParam(defaultValue = "patient_page") String source) {
        return conversationService.getOrCreateConversationForPatient(patientId, type, source);
    }

    @GetMapping("/patient/{patientId}/all")
    @PreAuthorize("hasAnyRole('CLINIC_ADMIN', 'RECEPTIONIST', 'SUPER_ADMIN')")
    public PageResponse<ConversationResponse> patientConversations(
            @PathVariable UUID patientId,
            @PageableDefault(size = 20) Pageable pageable) {
        return conversationService.getPatientConversations(patientId, pageable);
    }

    @GetMapping("/patient/{patientId}/history")
    @PreAuthorize("hasAnyRole('CLINIC_ADMIN', 'RECEPTIONIST', 'SUPER_ADMIN')")
    public PatientConversationHistoryResponse patientConversationHistory(@PathVariable UUID patientId) {
        return conversationService.getPatientConversationHistory(patientId);
    }

    @GetMapping("/patient/{patientId}/timeline")
    @PreAuthorize("hasAnyRole('CLINIC_ADMIN', 'RECEPTIONIST', 'SUPER_ADMIN')")
    public List<PatientTimelineItemResponse> patientTimeline(@PathVariable UUID patientId) {
        return conversationService.getPatientTimeline(patientId);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('CLINIC_ADMIN', 'RECEPTIONIST', 'SUPER_ADMIN')")
    public ConversationResponse get(@PathVariable UUID id) {
        return conversationService.getConversation(id);
    }

    @GetMapping("/{id}/messages")
    @PreAuthorize("hasAnyRole('CLINIC_ADMIN', 'RECEPTIONIST', 'SUPER_ADMIN')")
    public PageResponse<ConversationMessageResponse> getMessages(
            @PathVariable UUID id,
            @PageableDefault(size = 50) Pageable pageable) {
        return conversationService.getMessages(id, pageable);
    }

    @PostMapping("/{id}/messages")
    @PreAuthorize("hasAnyRole('CLINIC_ADMIN', 'RECEPTIONIST', 'SUPER_ADMIN')")
    public ConversationMessageResponse sendMessage(
            @PathVariable UUID id,
            @Valid @RequestBody SendMessageRequest request) {
        return conversationService.sendMessage(id, request);
    }

    @PostMapping("/{id}/system-messages")
    @PreAuthorize("hasAnyRole('CLINIC_ADMIN', 'RECEPTIONIST', 'SUPER_ADMIN')")
    public ConversationMessageResponse addSystemMessage(
            @PathVariable UUID id,
            @Valid @RequestBody SystemMessageRequest request) {
        return conversationService.addSystemMessage(id, request.message());
    }

    @PostMapping("/{id}/assign")
    @PreAuthorize("hasAnyRole('CLINIC_ADMIN', 'RECEPTIONIST', 'SUPER_ADMIN')")
    public ResponseEntity<Void> assign(
            @PathVariable UUID id,
            @Valid @RequestBody AssignConversationRequest request) {
        conversationService.assignConversation(id, request.userId());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/close")
    @PreAuthorize("hasAnyRole('CLINIC_ADMIN', 'RECEPTIONIST', 'SUPER_ADMIN')")
    public ResponseEntity<Void> close(@PathVariable UUID id) {
        conversationService.closeConversation(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/reopen")
    @PreAuthorize("hasAnyRole('CLINIC_ADMIN', 'RECEPTIONIST', 'SUPER_ADMIN')")
    public ResponseEntity<Void> reopen(@PathVariable UUID id) {
        conversationService.reopenConversation(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/read")
    @PreAuthorize("hasAnyRole('CLINIC_ADMIN', 'RECEPTIONIST', 'SUPER_ADMIN')")
    public ResponseEntity<Void> markAsRead(@PathVariable UUID id) {
        conversationService.markAsRead(id);
        return ResponseEntity.noContent().build();
    }
    @GetMapping("/summary")
    @PreAuthorize("hasAnyRole('CLINIC_ADMIN', 'RECEPTIONIST', 'SUPER_ADMIN')")
    public ConversationSummaryResponse getSummary() {
        return conversationService.getSummary();
    }
}
