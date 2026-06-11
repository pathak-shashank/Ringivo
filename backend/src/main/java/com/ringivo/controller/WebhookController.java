package com.ringivo.controller;

import com.ringivo.dto.IvrLogResponse;
import com.ringivo.dto.IvrWebhookRequest;
import com.ringivo.dto.MissedCallResponse;
import com.ringivo.dto.MissedCallWebhookRequest;
import com.ringivo.service.IvrService;
import com.ringivo.service.MissedCallService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/webhooks")
@RequiredArgsConstructor
public class WebhookController {
    private final MissedCallService missedCallService;
    private final IvrService ivrService;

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
}
