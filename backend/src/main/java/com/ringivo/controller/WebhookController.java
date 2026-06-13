package com.ringivo.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.ringivo.config.WhatsappProperties;
import com.ringivo.dto.IvrLogResponse;
import com.ringivo.dto.IvrWebhookRequest;
import com.ringivo.dto.MessageResponse;
import com.ringivo.dto.MissedCallResponse;
import com.ringivo.dto.MissedCallWebhookRequest;
import com.ringivo.dto.WhatsappWebhookPayload;
import com.ringivo.service.IvrService;
import com.ringivo.service.MissedCallService;
import com.ringivo.service.WhatsappInboundService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/webhooks")
@RequiredArgsConstructor
public class WebhookController {
    private final MissedCallService missedCallService;
    private final IvrService ivrService;
    private final WhatsappInboundService whatsappInboundService;
    private final WhatsappProperties whatsappProperties;

    @PostMapping("/missed-call")
    @ResponseStatus(HttpStatus.CREATED)
    public MissedCallResponse missedCall(@Valid @RequestBody MissedCallWebhookRequest request) {
        return missedCallService.recordMissedCall(request);
    }

    @PostMapping("/ivr")
    @ResponseStatus(HttpStatus.CREATED)
    public IvrLogResponse ivr(@Valid @RequestBody IvrWebhookRequest request) {
        return ivrService.recordSelection(request);
    }

    @PostMapping("/whatsapp")
    public MessageResponse whatsapp(@RequestBody WhatsappWebhookPayload payload) {
        return whatsappInboundService.handleIncoming(payload);
    }

    @GetMapping("/whatsapp")
    public ResponseEntity<String> verifyWhatsappWebhook(
            @RequestParam(name = "hub.mode", required = false) String mode,
            @RequestParam(name = "hub.verify_token", required = false) String verifyToken,
            @RequestParam(name = "hub.challenge", required = false) String challenge) {
        if ("subscribe".equals(mode) && whatsappProperties.webhookVerifyToken().equals(verifyToken)) {
            return ResponseEntity.ok(challenge == null ? "" : challenge);
        }
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Invalid WhatsApp webhook verification token");
    }
}
