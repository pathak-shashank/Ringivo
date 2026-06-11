package com.ringivo.controller;

import com.ringivo.dto.ClinicRequest;
import com.ringivo.dto.ClinicResponse;
import com.ringivo.dto.MessageResponse;
import com.ringivo.dto.PageResponse;
import com.ringivo.service.ClinicService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/clinics")
@RequiredArgsConstructor
@PreAuthorize("hasRole('SUPER_ADMIN')")
public class ClinicController {
    private final ClinicService clinicService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ClinicResponse create(@Valid @RequestBody ClinicRequest request) {
        return clinicService.create(request);
    }

    @GetMapping
    public PageResponse<ClinicResponse> list(@PageableDefault(sort = "name") Pageable pageable) {
        return clinicService.list(pageable);
    }

    @GetMapping("/{id}")
    public ClinicResponse get(@PathVariable UUID id) {
        return clinicService.get(id);
    }

    @PutMapping("/{id}")
    public ClinicResponse update(@PathVariable UUID id, @Valid @RequestBody ClinicRequest request) {
        return clinicService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<MessageResponse> delete(@PathVariable UUID id) {
        clinicService.delete(id);
        return ResponseEntity.ok(new MessageResponse("Clinic deactivated"));
    }
}
