package com.ringivo.controller;

import com.ringivo.dto.ClinicResponse;
import com.ringivo.dto.ClinicSettingsRequest;
import com.ringivo.dto.ClinicSettingsResponse;
import com.ringivo.service.ClinicSettingsService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/settings")
@RequiredArgsConstructor
public class SettingsController {
    private final ClinicSettingsService clinicSettingsService;

    @GetMapping("/clinic")
    public ClinicResponse clinic() {
        return clinicSettingsService.currentClinic();
    }

    @GetMapping
    public ClinicSettingsResponse settings() {
        return clinicSettingsService.getSettings();
    }

    @PutMapping
    public ClinicSettingsResponse update(@Valid @RequestBody ClinicSettingsRequest request) {
        return clinicSettingsService.updateSettings(request);
    }
}
