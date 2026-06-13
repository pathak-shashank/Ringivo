package com.ringivo.controller;

import com.ringivo.dto.MissedCallEventResponse;
import com.ringivo.dto.MissedCallResponse;
import com.ringivo.dto.PageResponse;
import com.ringivo.service.MissedCallService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/missed-calls")
@RequiredArgsConstructor
public class MissedCallController {
    private final MissedCallService missedCallService;

    @GetMapping
    public PageResponse<MissedCallResponse> list(
            @org.springframework.web.bind.annotation.RequestParam(required = false) String patientMobile,
            @PageableDefault(sort = "receivedAt") Pageable pageable) {
        return missedCallService.list(patientMobile, pageable);
    }

    @GetMapping("/{id}/events")
    public List<MissedCallEventResponse> events(@PathVariable UUID id) {
        return missedCallService.events(id);
    }

    @PatchMapping("/{id}/recover")
    public MissedCallResponse recover(@PathVariable UUID id) {
        return missedCallService.markRecovered(id);
    }

    @PostMapping("/simulate-callback")
    public MissedCallResponse simulateCallback(@RequestBody SimulateCallbackRequest request) {
        return missedCallService.simulateCallbackRequest(request.patientName(), request.patientMobile());
    }

    public record SimulateCallbackRequest(String patientName, String patientMobile) {}
}
