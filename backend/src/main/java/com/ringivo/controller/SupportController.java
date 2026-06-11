package com.ringivo.controller;

import com.ringivo.dto.MessageResponse;
import com.ringivo.dto.SupportRequest;
import com.ringivo.service.SupportService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/support")
@RequiredArgsConstructor
public class SupportController {
    private final SupportService supportService;

    @PostMapping
    public MessageResponse submit(@Valid @RequestBody SupportRequest request) {
        return supportService.submit(request);
    }
}
